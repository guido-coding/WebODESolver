package nl.guidobreuer.webodesolver.controller;

import java.io.IOException;
import java.text.DateFormat;
import java.util.Date;
import java.util.List;
import java.util.Map;

import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import equationparser.InvalidEquationException;
import jakarta.servlet.http.HttpServletRequest;
import nl.guidobreuer.webodesolver.dto.input.IntegrationInstructionDTO;
import nl.guidobreuer.webodesolver.dto.input.ModelConstantsDTO;
import nl.guidobreuer.webodesolver.dto.output.GraphDTO;
import nl.guidobreuer.webodesolver.dto.output.ParamEstimationDTO;
import nl.guidobreuer.webodesolver.exception.InvalidInputException;
import nl.guidobreuer.webodesolver.model.DatasetBuilder;
import nl.guidobreuer.webodesolver.util.BucketManager;
import nl.guidobreuer.webodesolver.model.Integrator;
import nl.guidobreuer.webodesolver.model.ODEModel;
import nl.guidobreuer.webodesolver.model.optimization.ParameterEstimator;


@RestController
public class WebOdeSolverController {
	

	
	@CrossOrigin(origins = {"http://localhost:5173", "http://localhost:4173", "https://apps.guidobreuer.nl"})
	@PostMapping("/plotuserdata")
	public List<GraphDTO> plotUserdata(
			HttpServletRequest request,
			@RequestBody Map<String, Object> body) throws InvalidEquationException, InvalidInputException {

		
		String ip = BucketManager.checkBucket(request);
		long start = System.currentTimeMillis();
		
		IntegrationInstructionDTO integrationInstruction = IntegrationInstructionDTO.createIntegrationInstruction(body);
		ODEModel model = new ODEModel(integrationInstruction.odeModel());
		
		//load user data to fit model to
		Map<String, double[]> expdata = null;
		try {
			expdata = DatasetBuilder.mapData(integrationInstruction.expdata());
		} catch (NumberFormatException | IOException e) {
			throw new IllegalStateException("No (valid) data provided to be used to fit model.");
		}
		if (expdata == null) {
			throw new IllegalStateException("No input data provided that can be shown.");
		}
		
		//create output
		List<GraphDTO> output = DatasetBuilder.createDataset();
		DatasetBuilder.appendUserdataDataset(output, expdata, model);
		
		long end = System.currentTimeMillis();
		System.out.print(ip + " --- ");
		System.out.print(DateFormat.getDateTimeInstance().format(new Date()) + " --- ");
		System.out.print("Plot user data --- ");
		System.out.println("duration: " + (end-start) + " ms");
		
		return output;
	}
	
	
	
	@CrossOrigin(origins = {"http://localhost:5173", "http://localhost:4173", "https://apps.guidobreuer.nl"})
	@PostMapping("/estimateparams")
	public ParamEstimationDTO estimateParams(
			HttpServletRequest request,
			@RequestBody Map<String, Object> body) throws InvalidEquationException, InvalidInputException {

		String ip = BucketManager.checkBucket(request);
		
		long start = System.currentTimeMillis();
		
		//extract all parameters and setup model
		IntegrationInstructionDTO integrationInstruction = IntegrationInstructionDTO.createIntegrationInstruction(body);
		ODEModel model = new ODEModel(integrationInstruction.odeModel());
		Map<String, ModelConstantsDTO> modelParams = ModelConstantsDTO.createModelConstantsMap(integrationInstruction.odeModel().constants());
		
		//load user data to fit model to
		Map<String, double[]> expdata = null;
		try {
			expdata = DatasetBuilder.mapData(integrationInstruction.expdata());
		} catch (NumberFormatException | IOException e) {
			throw new IllegalStateException("No (valid) data provided to be used to fit model.");
		}
		if (expdata == null) {
			throw new IllegalStateException("No input data provided that is needed to fit parameters. Either integrate the model without fitting or specify input data.");
		}
		
		
		//estimate parameters
		ParameterEstimator estimator = ParameterEstimator.getParameterEstimator(
				body.get("optimizationalgorithm").toString(),
				integrationInstruction.integrationParameters().algorithm(),
				integrationInstruction.integrationParameters().start(), 
				integrationInstruction.integrationParameters().end(), 
				integrationInstruction.integrationParameters().stepsize(), 
				model,
				expdata);
		Map<String, Double> estimatedParameters = estimator.estimateParameters(modelParams);
		
		
		//set model parameters to estimated parameters
		modelParams.keySet().forEach(var -> {
			model.setConstantValue(var, estimatedParameters.get(var));
		});

		//integrate model
		Integrator integrator = new Integrator(integrationInstruction.integrationParameters().algorithm());
		List<Map<String, Double>> result = integrator.integrate(integrationInstruction.integrationParameters().start(), integrationInstruction.integrationParameters().end(), integrationInstruction.integrationParameters().stepsize(), model);
		
		//create output
		List<GraphDTO> output = DatasetBuilder.createDataset(model);
		DatasetBuilder.appendModelDataset(output, result, model);
		DatasetBuilder.appendUserdataDataset(output, expdata, model);
		
		long end = System.currentTimeMillis();
		System.out.print(ip + " --- ");
		System.out.print(DateFormat.getDateTimeInstance().format(new Date()) + " --- ");
		System.out.print("Estimate parameters --- ");
		System.out.println("duration: " + (end-start) + " ms");
		
		return new ParamEstimationDTO(
				output,
				estimatedParameters
				);
	}
	
	
	
	@CrossOrigin(origins = {"http://localhost:5173", "http://localhost:4173", "https://apps.guidobreuer.nl"})
	@PostMapping("/integrate")
	public List<GraphDTO> integrate(
			HttpServletRequest request,
			@RequestBody Map<String, Object> body) throws InvalidEquationException, InvalidInputException {

		String ip = BucketManager.checkBucket(request);
		
		long start = System.currentTimeMillis();
		
		IntegrationInstructionDTO integrationInstruction = IntegrationInstructionDTO.createIntegrationInstruction(body);
		
		ODEModel model = new ODEModel(integrationInstruction.odeModel());
		Integrator integrator = new Integrator(integrationInstruction.integrationParameters().algorithm());
		List<Map<String, Double>> result = integrator.integrate(integrationInstruction.integrationParameters().start(), integrationInstruction.integrationParameters().end(), integrationInstruction.integrationParameters().stepsize(), model);
		
		Map<String, double[]> expdata = null;
		try {
			expdata = DatasetBuilder.mapData(integrationInstruction.expdata());
		} catch (NumberFormatException | IOException e) {
			System.err.println(e.getMessage());
		}
		
		List<GraphDTO> output = DatasetBuilder.createDataset(model);
		DatasetBuilder.appendModelDataset(output, result, model);
		DatasetBuilder.appendUserdataDataset(output, expdata, model);
		
		
		long end = System.currentTimeMillis();
		System.out.print(ip + " --- ");
		System.out.print(DateFormat.getDateTimeInstance().format(new Date()) + " --- ");
		System.out.print("Integrate --- ");		
		System.out.println("duration: " + (end-start) + " ms");
		return output;

	}
	
	
	@CrossOrigin(origins = {"http://localhost:5173", "http://localhost:4173", "https://apps.guidobreuer.nl"})
	@PostMapping("/integrate/{variable}")
	public List<GraphDTO> variable(
			HttpServletRequest request,
			@RequestBody Map<String, Object> body,
			@PathVariable String variable) throws InvalidEquationException, InvalidInputException {
		
		String ip = BucketManager.checkBucket(request);
		
		long start = System.currentTimeMillis();
		
		IntegrationInstructionDTO integrationInstruction = IntegrationInstructionDTO.createIntegrationInstruction(body);
		ODEModel model = new ODEModel(integrationInstruction.odeModel());
		Integrator integrator = new Integrator(integrationInstruction.integrationParameters().algorithm());
		
		//get user data
		Map<String, double[]> expdata = null;
		try {
			expdata = DatasetBuilder.mapData(integrationInstruction.expdata());
		} catch (NumberFormatException | IOException e) {
			System.err.println(e.getMessage());
		}

		
		//create output
		List<GraphDTO> output = DatasetBuilder.createDataset(model);
		DatasetBuilder.appendUserdataDataset(output, expdata, model);

		
		//model data
		double baseValue = model.getConstantValue(variable);
		
		for (double d = 0.5; d <= 1.51; d += 0.25) {
			double constvalue = baseValue * d;
			model.setConstantValue(variable, constvalue);
			List<Map<String, Double>> result = integrator.integrate(
					integrationInstruction.integrationParameters().start(), 
					integrationInstruction.integrationParameters().end(), 
					integrationInstruction.integrationParameters().stepsize(), 
					model);
			
			//String suffix = variable + "=" + constvalue + " " + model.getConstantUoM(variable);
			String suffix = "%s = %6.3f %s".formatted(variable, constvalue,  model.getConstantUoM(variable));
			DatasetBuilder.appendModelDataset(output, result, model, suffix);
		}
		
		
		long end = System.currentTimeMillis();
		System.out.print(ip + " --- ");
		System.out.print(DateFormat.getDateTimeInstance().format(new Date()) + " --- ");
		System.out.print("Sensitivity analysis --- ");
		System.out.println("duration: " + (end-start) + " ms");
		
		return output;
	}
	
	
	
	


}
