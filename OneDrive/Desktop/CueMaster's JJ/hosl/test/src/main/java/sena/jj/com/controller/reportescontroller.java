package sena.jj.com.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;


@Controller
public class reportescontroller {
	
	@GetMapping("/reporetes")
	public String reportes(){
		return "indextejo/reportes";
	}

}
