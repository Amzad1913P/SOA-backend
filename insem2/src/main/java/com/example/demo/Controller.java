package com.example.demo;

import java.util.HashMap;
import java.util.Map;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/ms1")
public class Controller {
	@GetMapping("/add")
	  public Object add(@RequestParam("a") int a, @RequestParam("b") int b) {
		Map<String, String> response = new HashMap<>();
		response.put("code", "200");
        response.put("message", "MS1.1 Addition = "+(a+b));
		  return response;
	  }

}
