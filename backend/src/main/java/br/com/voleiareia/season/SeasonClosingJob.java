package br.com.voleiareia.season;

import java.time.*;
import org.slf4j.*;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
class SeasonClosingJob {
    private static final Logger log = LoggerFactory.getLogger(SeasonClosingJob.class);
    private final SeasonRepository repo;
    private final SeasonService service;
    private final Clock clock;

    SeasonClosingJob(SeasonRepository repo, SeasonService service, Clock clock) {
        this.repo = repo; this.service = service; this.clock = clock;
    }

    @Scheduled(cron = "0 5 * * * *", zone = "${app.zone}")
    void encerrarVencidas() {
        for (var s : repo.findVencidas(LocalDate.now(clock))) {
            try { service.encerrarVencida(s.getCircleId(), s.getId()); } // uma transação por período
            catch (RuntimeException e) { log.error("Falha ao encerrar período {}", s.getId(), e); }
        }
    }
}
