package br.com.cidadesbrasil.controller;

import br.com.cidadesbrasil.service.CityService;
import br.com.cidadesbrasil.service.CityService.CityDto;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class CityController {

    private final CityService service;

    public CityController(CityService service) {
        this.service = service;
    }

    public record CreateCityRequest(
            String name,
            String stateUf,
            String region,
            Integer foundedYear,
            String summary,
            String historyText,
            String curiosities,
            String landmarks,
            String contributedBy
    ) {}

    public record CreateStoryRequest(
            String title,
            String content,
            String authorName
    ) {}

    @GetMapping("/health")
    public Map<String, Object> health() {
        return service.getStats();
    }

    @GetMapping("/cities")
    public List<CityDto> list(
            @RequestParam(required = false) String region,
            @RequestParam(required = false) String search
    ) {
        return service.listCities(region, search);
    }

    @GetMapping("/cities/{id}")
    public CityDto detail(@PathVariable Long id) {
        return service.getCity(id);
    }

    @PostMapping("/cities")
    @ResponseStatus(HttpStatus.CREATED)
    public CityDto create(@RequestBody CreateCityRequest req) {
        return service.createCity(
                req.name(), req.stateUf(), req.region(), req.foundedYear(),
                req.summary(), req.historyText(), req.curiosities(), req.landmarks(), req.contributedBy()
        );
    }

    @PostMapping("/cities/{id}/stories")
    @ResponseStatus(HttpStatus.CREATED)
    public CityDto addStory(@PathVariable Long id, @RequestBody CreateStoryRequest req) {
        return service.addStory(id, req.title(), req.content(), req.authorName());
    }
}
