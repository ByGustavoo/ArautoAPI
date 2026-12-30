package br.com.arautoapi.service.sessao;

import br.com.arautoapi.exceptions.MuitasTentativasException;
import br.com.arautoapi.model.entity.sessao.TentativaLogin;
import br.com.arautoapi.repository.sessao.TentativaLoginRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.OffsetDateTime;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
@RequiredArgsConstructor
public class TentativaLoginService {

    private static final short ERROS_ATE_A_ESPERA = 5;
    private static final Duration ESPERA = Duration.ofMinutes(5);

    private final TentativaLoginRepository tentativaLoginRepository;

    @Transactional(noRollbackFor = MuitasTentativasException.class)
    public void validarEspera(String usuario) {
        tentativaLoginRepository.travar(usuario);

        tentativaLoginRepository.findById(usuario)
                .filter(tentativa -> emEspera(tentativa.getBloqueadoAte()))
                .ifPresent(tentativa -> recusar(usuario, tentativa.getBloqueadoAte()));
    }

    @Transactional(noRollbackFor = MuitasTentativasException.class)
    public void salvarErro(String usuario) {
        var tentativa = tentativaLoginRepository.findById(usuario).orElseGet(() -> criar(usuario));

        if (tentativa.getBloqueadoAte() != null) {
            tentativa.setErros((short) 0);
            tentativa.setBloqueadoAte(null);
        }

        tentativa.setErros((short) (tentativa.getErros() + 1));

        if (tentativa.getErros() == ERROS_ATE_A_ESPERA) {
            tentativa.setBloqueadoAte(OffsetDateTime.now().plus(ESPERA));
        }

        tentativaLoginRepository.save(tentativa);

        if (tentativa.getBloqueadoAte() != null) {
            recusar(usuario, tentativa.getBloqueadoAte());
        }
    }

    @Transactional
    public void deletar(String usuario) {
        tentativaLoginRepository.deleteById(usuario);
    }

    @Transactional
    @Scheduled(fixedRate = 1, timeUnit = TimeUnit.HOURS)
    public void deletarAntigas() {
        tentativaLoginRepository.deletarAnterioresA(OffsetDateTime.now().minusDays(1));
    }

    private TentativaLogin criar(String usuario) {
        var tentativa = new TentativaLogin();
        tentativa.setUsuario(usuario);
        return tentativa;
    }

    private boolean emEspera(OffsetDateTime bloqueadoAte) {
        return bloqueadoAte != null && bloqueadoAte.isAfter(OffsetDateTime.now());
    }

    private void recusar(String usuario, OffsetDateTime bloqueadoAte) {
        var espera = Duration.between(OffsetDateTime.now(), bloqueadoAte);
        var minutos = espera.plusSeconds(59).toMinutes();

        log.warn("Login em espera por erros seguidos! - Usuário: {}", usuario);
        throw new MuitasTentativasException("Muitas tentativas. Tente de novo em " + minutos + (minutos == 1 ? " minuto!" : " minutos!"), espera);
    }
}