package nl.guidobreuer.webodesolver;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 
 * <ul>
 * <li>Controllers accept input.
 * <li>IntegrationInstructionDTO is created from input
 * <li>ODEModel is created from IntegrationInstructionDTO
 * <li>Integrator is created from IntegrationInstructionDTO
 * <li>Model is integrated step by step. Integrator calls the IntegrationAlgorithm's getDifferentials function that in turn makes calls to ODEModel's solveEquations function.
 * <li>For each timepoint, the result is stored in a Map containing key/value pairs for each variable.
 * <li>Results for all timepoints are stored in a List.
 * <li>The result is converted to a GraphDTO for each variable and returned as a List of GraphDTOs (one entry for each variable).
 * <li>For parameter estimation or sensitivity analysis, the integration is performed multiple times using different inputs.
 * </ul>
 */
@SpringBootApplication
public class WebOdeSolver {
	
	public static void main(String[] args) {
		SpringApplication.run(WebOdeSolver.class, args);
	}
	
}
