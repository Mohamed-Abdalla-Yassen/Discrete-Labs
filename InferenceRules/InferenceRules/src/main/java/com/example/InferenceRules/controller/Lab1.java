package com.example.InferenceRules.controller;

import com.example.InferenceRules.model.parameters;
import com.example.InferenceRules.Service.LogicInference;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping
@CrossOrigin(origins = "http://localhost:4200")
public class Lab1 {

    private final LogicInference service;
    public Lab1(LogicInference service) {
        this.service = service;
    }

    @PostMapping
    public String solve(@RequestBody parameters expressions){
        String exp1 = expressions.getExp1();
        String exp2 = expressions.getExp2();
        return service.solve(exp1,exp2);
    }
}
