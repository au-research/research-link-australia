package au.edu.ardc.rla.controller;

import au.edu.ardc.rla.config.ApplicationProperties;
import au.edu.ardc.rla.service.ElasticSearchService;
import au.edu.ardc.rla.service.KibanaService;
import au.edu.ardc.rla.service.TooltipService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import java.io.IOException;


@Controller
public class HomeController {

    Logger log = LoggerFactory.getLogger(HomeController.class);

    ElasticSearchService elasticSearchService;

    KibanaService kibanaService;

    ApplicationProperties applicationProperties;

    TooltipService tooltipService;

    public HomeController(ElasticSearchService elasticSearchService, ApplicationProperties applicationProperties,
                          KibanaService kibanaService, TooltipService tooltipService) {
        this.elasticSearchService = elasticSearchService;
        this.applicationProperties = applicationProperties;
        this.kibanaService = kibanaService;
        this.tooltipService = tooltipService;
    }


    @GetMapping(value = {"/robots.txt", "robot.txt","/robots.text", "robot.text"}, produces = MediaType.TEXT_PLAIN_VALUE)
    @ResponseBody
    public String getRobotsTxt() {
        String environment =   applicationProperties.getEnvironment();
        if(environment != null && environment.equalsIgnoreCase("production")) {
            return "User-agent: *\n" +
                    "Allow: /\n";
        }else{
            return "User-agent: *\n" +
                    "Disallow: /\n";
        }
    }

    @GetMapping("/")
    public String show(Model model) throws IOException {
        model.addAttribute("portalFilters", elasticSearchService.portalFilters());
        model.addAttribute("targetFilters", elasticSearchService.targetFilters());
        model.addAttribute("advancedSearchResearcher", elasticSearchService.advancedSearchResearcher());
        model.addAttribute("advancedSearchOrganisation", elasticSearchService.advancedSearchOrganisation());
        model.addAttribute("advancedSearchGrant", elasticSearchService.advancedSearchGrant());
        model.addAttribute("portalName", applicationProperties.getPortalName());
        model.addAttribute("environment", applicationProperties.getEnvironment());
        model.addAttribute("dashboards", kibanaService.listDashboards("published"));
        model.addAttribute("tooltips", tooltipService.loadTooltipModel());
        return "home";
    }

}
