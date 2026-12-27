package inpt.master.data.ai.modelregistry.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/** Expose le commit Git de l'image déployée (traçabilité). */
@RestController
@RequestMapping("/api/info")
public class InfoController {

    @Value("${app.commit:unknown}")
    private String commit;

    @GetMapping
    public Map<String, String> info() {
	return Map.of("application", "model-registry", "commit", commit, "version", "1.1");
    }
}
