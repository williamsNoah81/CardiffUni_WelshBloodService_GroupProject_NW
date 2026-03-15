package uk.ac.cf.spring.wbs.wbs_groupproject_team9.hospitalDirectory;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;

@Controller
//@RequestMapping("/lab")
public class HdController {

    private final HdService hdService;

    public HdController(HdService hdService) {
        this.hdService = hdService;
    }

    @GetMapping("/lab/hospitalDirectory")
    public String showHospitalDirectory(Model model){

        List<HdDTO> hospitals = hdService.getAllHospitals();

//        // --- DEBUGGING BLOCK START ---
//        System.out.println("--------------------------------------------------");
//        System.out.println("FOUND " + hospitals.size() + " HOSPITALS");
//        for (HdDTO h : hospitals) {
//            System.out.println("Name: '" + h.getName() + "' | Code: '" + h.getCode() + "'");
//        }
//        System.out.println("--------------------------------------------------");
//        // --- DEBUGGING BLOCK END ---

        model.addAttribute("hospitals", hospitals);

        return "/hospitalDirectory/hospitalDirectory";
    }
}
