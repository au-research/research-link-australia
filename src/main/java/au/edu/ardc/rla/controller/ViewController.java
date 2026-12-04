package au.edu.ardc.rla.controller;

import au.edu.ardc.rla.config.ApplicationProperties;
import au.edu.ardc.rla.elastic.*;
import au.edu.ardc.rla.model.Dashboard;
import au.edu.ardc.rla.service.*;
import org.apache.commons.lang3.StringEscapeUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import javax.servlet.http.HttpServletRequest;

import org.springframework.web.bind.annotation.RequestParam;
import java.util.List;
import java.util.Optional;

/**
 * Controller serving the view page
 */
@Controller
public class ViewController {

	Logger log = LoggerFactory.getLogger(ViewController.class);

	ResearcherService researcherService;

	GrantService grantService;

	OrganisationService organisationService;
	UserService userService;

	ApplicationProperties applicationProperties;

	ElasticSearchService elasticSearchService;

	KibanaService kibanaService;

	TooltipService tooltipService;

	public ViewController(OrganisationService organisationService, GrantService grantService,
						  ResearcherService researcherService, UserService userService,
						  ApplicationProperties applicationProperties,
						  KibanaService kibanaService, ElasticSearchService elasticSearchService,TooltipService tooltipService) {
		this.researcherService = researcherService;
		this.organisationService = organisationService;
		this.grantService = grantService;
		this.userService = userService;
		this.applicationProperties = applicationProperties;
		this.elasticSearchService = elasticSearchService;
		this.kibanaService = kibanaService;
		this.tooltipService = tooltipService;
	}

	/**
	 * Primary Controller for generating landing page for a record
	 * @param request the current {@link HttpServletRequest} to check if the user is
	 * logged in
	 * @param model the {@link Model} for UI rendering
	 * @return the thymeleaf template string that will be used
	 * @throws Exception bubbled up exception
	 */


	@GetMapping("/view/researcher")
	public String showById(HttpServletRequest request, Model model, @RequestParam String id) throws Exception {
		Optional<ResearcherDocument> researcher = researcherService.getById(id);
		ResearcherDocument researcherDocument = researcher.orElse(null);
		model.addAttribute("researcher", researcherDocument);
		model.addAttribute("tooltips", tooltipService.loadTooltipModel());
		return "viewResearcher";
	}

	@GetMapping("/view/grant")
	public String showGrantById(HttpServletRequest request, Model model, @RequestParam String id) throws Exception {
		Optional<GrantDocument> grant = grantService.getById(id);
		model.addAttribute("grant", grant.orElse(null));
		return "viewGrant";
	}

	@GetMapping("/view/organisation")
	public String showOrganisationById(HttpServletRequest request, Model model, @RequestParam String id) throws Exception {
		Optional<OrganisationDocument> organisation = organisationService.getById(id);

		//o
		OrganisationDocument organisationDocument = organisation.orElse(null);
		List<RegistryObjectDocument> instruments = organisationDocument != null ? organisationDocument.getInstruments() : null;

		if(instruments != null) {
			for(RegistryObjectDocument instrument: instruments) {
				List<String> descriptions = instrument.getDescriptions();
				if (descriptions != null) {
					for (int i = 0; i < descriptions.size(); i++) {
						String description = descriptions.get(i);
						String cleanDescription = StringEscapeUtils.unescapeHtml4(description).replaceAll("<[^>]*>", "");
						descriptions.set(i, cleanDescription);
					}
				}
			}
		}

		model.addAttribute("organisation", organisationDocument);
		return "viewOrganisation";
	}
	@GetMapping("/dashboardList/{type}")
	public String showDashboardList(HttpServletRequest request, Model model, @PathVariable String type) throws Exception {
		List<Dashboard> dashboards = kibanaService.listDashboards(type);
		model.addAttribute("dashboards", dashboards);
		model.addAttribute("srcUrl" , applicationProperties.getKibanaUrl()+"/s/"+type+"/app/dashboards#/view/");
		return "dashboardList";
	}

	@GetMapping("/dashboard/{space}/{id}")
	public String showDashboard(HttpServletRequest request, Model model, @PathVariable String space, @PathVariable String id) throws Exception {
		model.addAttribute("dashboard", id);
		model.addAttribute("space", space);
		model.addAttribute("src" , applicationProperties.getKibanaUrl()+"/s/"+space+"/app/dashboards#/view/"+id+"?embed=true");

		System.out.print(model);
		return "dashboard";
	}
	@GetMapping("/about")
	public String showAbout(HttpServletRequest request, Model model) throws Exception {
		model.addAttribute("portalFilters", elasticSearchService.portalFilters());
		return "about";
	}
	@GetMapping("/roadmap")
	public String showRoadmap(HttpServletRequest request, Model model) throws Exception {
		model.addAttribute("portalFilters", elasticSearchService.portalFilters());
		return "roadmap";
	}

	@GetMapping("/disclaimer")
	public String showDisclaimer(HttpServletRequest request, Model model) throws Exception {
		model.addAttribute("portalFilters", elasticSearchService.portalFilters());
		return "disclaimer";
	}
	@GetMapping("/privacyPolicy")
	public String showPolicyr(HttpServletRequest request, Model model) throws Exception {
		model.addAttribute("portalFilters", elasticSearchService.portalFilters());
		return "privacyPolicy";
	}

	@GetMapping("/searchGuide")
	public String showSearchGuide(HttpServletRequest request, Model model) throws Exception {
		model.addAttribute("portalFilters", elasticSearchService.portalFilters());
		return "searchGuide";
	}

}
