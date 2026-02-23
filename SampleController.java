import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.concurrent.CompletableFuture;

@RestController
public class SampleController {
    private final AsyncService asyncService;

    public SampleController(AsyncService asyncService) {
        this.asyncService = asyncService;
    }

    @GetMapping("/demo")
    public CompletableFuture<String> demo(@RequestParam(defaultValue = "1") String id) {
        return asyncService.callSlowService(id);
    }
}
