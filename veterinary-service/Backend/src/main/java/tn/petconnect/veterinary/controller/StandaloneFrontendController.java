package tn.petconnect.veterinary.controller;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
/** SPA fallback used only in the optional packaged demonstration. */
@Controller @Profile("standalone")
public class StandaloneFrontendController {
 @GetMapping({"/veterinary","/appointments","/dashboard","/history","/planning","/consultations","/admin","/secretariat"})
 public String frontend(){return "forward:/index.html";}
}
