package nl.guidobreuer.webodesolver.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import equationparser.InvalidEquationException;
import jakarta.servlet.http.HttpServletRequest;
import nl.guidobreuer.webodesolver.dto.IntegrationInstructionDTO;
import nl.guidobreuer.webodesolver.exception.InvalidInputException;
import nl.guidobreuer.webodesolver.model.Integrator;
import nl.guidobreuer.webodesolver.model.ODEModel;

@RestController
public class SensitivityAnalysisController {

	@CrossOrigin(origins = {"http://localhost:5173", "http://localhost:4173", "https://apps.guidobreuer.nl"})
	@PostMapping("/integrate2d/{constant1}/{constant2}/{variable}")
	public ResponseEntity<Result[][]> sensitivity2d(
			HttpServletRequest request,
			@RequestBody Map<String, Object> body,
			@PathVariable String constant1,
			@PathVariable String constant2,
			@PathVariable String variable) throws InvalidEquationException, InvalidInputException {
		
		
		
		IntegrationInstructionDTO integrationInstruction = IntegrationInstructionDTO.createIntegrationInstruction(body);
		ODEModel model = new ODEModel(integrationInstruction.odeModel());
		Integrator integrator = new Integrator(integrationInstruction.integrationParameters().algorithm());
		
		
		Result results[][] = new Result[5][5];
		
		
		double variable1base = model.getConstantValue(constant1);
		double variable2base = model.getConstantValue(constant2);
		
		for (int x = 0; x < 5; x++) {
			for (int y=0; y<5; y++) {
				
				double xValue = 0.5 + x*0.25;
				double yValue = 0.5 + y*0.25;
				xValue *= variable1base;
				yValue *= variable2base;
				
				model.setConstantValue(constant1, xValue);
				model.setConstantValue(constant2, yValue);				
				
				List<Map<String, Double>> result = integrator.integrate(
						integrationInstruction.integrationParameters().start(), 
						integrationInstruction.integrationParameters().end(), 
						integrationInstruction.integrationParameters().stepsize(), 
						model);
				
				Map<String, Double> finalValue = result.get(result.size()-1);
				double z = finalValue.get(variable);
				
				results[x][y] = new Result(
						xValue,
						yValue,
						z);
			}
		}
		
		
		return ResponseEntity.ok().body(results);
		
		
		
		
		
		
		/*
		Map<String, String> result = new HashMap<>();
		result.put("var 1", variable1);
		result.put("var 2", variable2);		
		return ResponseEntity.ok().body(result);
		*/
	}
	
	
	
	public static record Result(double x, double y, double z) {};
	
}
