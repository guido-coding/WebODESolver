package nl.guidobreuer.webodesolver.controller;

import java.io.IOException;
import java.text.DateFormat;
import java.time.Duration;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import equationparser.InvalidEquationException;
import io.github.bucket4j.Bucket;
import jakarta.servlet.http.HttpServletRequest;
import nl.guidobreuer.webodesolver.dto.GraphDTO;
import nl.guidobreuer.webodesolver.dto.IntegrationInstructionDTO;
import nl.guidobreuer.webodesolver.dto.ModelConstantsDTO;
import nl.guidobreuer.webodesolver.dto.ParamEstimationDTO;
import nl.guidobreuer.webodesolver.exception.InvalidInputException;
import nl.guidobreuer.webodesolver.model.DatasetBuilder;
import nl.guidobreuer.webodesolver.model.ParameterEstimator;
import nl.guidobreuer.webodesolver.model.Integrator;
import nl.guidobreuer.webodesolver.model.ODEModel;


@RestController
public class WebOdeSolverController {
	
	// bucket with capacity 10 tokens and with refilling speed 1 token per each 30 second
	private Bucket createBucket(String ip) {
		return Bucket.builder()
			      .addLimit(limit -> limit.capacity(10).refillGreedy(2, Duration.ofMinutes(1)))
			      .build();
	}
	
	private final Map<String, Bucket> bucketMap = new ConcurrentHashMap<>();
	
	private String extractClientIp(HttpServletRequest request) {
	    String header = request.getHeader("X-Forwarded-For");
	    if (header != null && !header.isBlank()) {
	        String[] ips = header.split(",");
	        return ips[0].trim();
	    }

	    String fallback = request.getHeader("X-Real-IP");
	    if (fallback != null && !fallback.isBlank()) {
	        return fallback.trim();
	    }

	    return request.getRemoteAddr();
	}
	
	private void checkBucket(HttpServletRequest request) {
		String ip = extractClientIp(request);
		Bucket bucket = bucketMap.computeIfAbsent(ip, this::createBucket);
		if (!bucket.tryConsume(1)) {
			throw new IllegalStateException("Server timeout. Too many requests. Please wait and try again.");
		}
	}
	
	@CrossOrigin(origins = {"http://localhost:5173", "http://localhost:4173", "https://apps.guidobreuer.nl"})
	@PostMapping("/plotuserdata")
	public List<GraphDTO> plotUserdata(
			HttpServletRequest request,
			@RequestBody Map<String, Object> body) throws InvalidEquationException, InvalidInputException {

		
		checkBucket(request);
		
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
		System.out.print(extractClientIp(request) + " --- ");
		System.out.print(DateFormat.getDateTimeInstance().format(new Date()) + ": --- ");
		System.out.println("duration: " + (end-start) + " ms");
		
		return output;
	}
	
	
	
	@CrossOrigin(origins = {"http://localhost:5173", "http://localhost:4173", "https://apps.guidobreuer.nl"})
	@PostMapping("/estimateparams")
	public ParamEstimationDTO estimateParams(
			HttpServletRequest request,
			@RequestBody Map<String, Object> body) throws InvalidEquationException, InvalidInputException {

		checkBucket(request);
		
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
		System.out.print(extractClientIp(request) + " --- ");
		System.out.print(DateFormat.getDateTimeInstance().format(new Date()) + ": --- ");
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

		checkBucket(request);
		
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
		System.out.print(extractClientIp(request) + " --- ");
		System.out.print(DateFormat.getDateTimeInstance().format(new Date()) + ": --- ");
		System.out.println("duration: " + (end-start) + " ms");
		
		return output;

	}
	
	
	@CrossOrigin(origins = {"http://localhost:5173", "http://localhost:4173", "https://apps.guidobreuer.nl"})
	@PostMapping("/integrate/{variable}")
	public List<GraphDTO> variable(
			HttpServletRequest request,
			@RequestBody Map<String, Object> body,
			@PathVariable String variable) throws InvalidEquationException, InvalidInputException {
		
		checkBucket(request);
		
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
		System.out.print(extractClientIp(request) + " --- ");
		System.out.print(DateFormat.getDateTimeInstance().format(new Date()) + ": --- ");
		System.out.println("duration: " + (end-start) + " ms");
		
		return output;
	}
	
	
	
	
	@ExceptionHandler(Exception.class)
	public ResponseEntity<String> handleInvalidInputException(Exception ex) {
		System.err.println(ex.getMessage());
		
		String errorMessage = ex.getClass().getSimpleName() + ": " + ex.getMessage();
		
		return ResponseEntity
				    .status(HttpStatus.INTERNAL_SERVER_ERROR)
				    .body(errorMessage);
	}

}
