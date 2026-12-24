package nl.guidobreuer.webodesolver.dto.input;

import java.util.Map;

import nl.guidobreuer.webodesolver.exception.InvalidInputException;

/**
 * 
 * DTO is used for input.
 * <p>
 * Data structure of IntegrationInstructionDTO:
 * 	-	IntegrationParametersDTO integrationParameters
 * 		- double start 
 * 		- double end 
 *  	- double stepsize
 *  	- String algorithm (a default algorithm will be used in case an invalid algorithm name is provided.)
 *	-	ODEModelDTO odeModel
 *		- String dependentVar
 *		- String uom
 *		- List&lt;ODEEquationDTO&gt; equations
 *			- String variable
 *			- String uom
 *			- String equation
 *			- String initialValue
 *			- boolean allownegative
 *		- List&lt;Map&lt;String, Object&gt;&gt; constants. The Object value in the Map should be either a String, Integer or Double. Otherwise an exception is thrown when a ODEModel is constructed using this IntegrationInstruction DTO.
 *	-	String expdata
 *	
 */
public record IntegrationInstructionDTO(
		IntegrationParametersDTO integrationParameters,
		ODEModelDTO odeModel,
		String expdata) {

	
	
	@SuppressWarnings("unchecked")
	public static IntegrationInstructionDTO createIntegrationInstruction(Map<String, Object> body) throws InvalidInputException {
		
		IntegrationParametersDTO integrationParameters = IntegrationParametersDTO.createIntegrationParameters(
				(Map<String, ?>) body.get("integrationParams"));
		
		ODEModelDTO odeModel = ODEModelDTO.createODEModel((Map<String, ?>) body.get("model"));
		
		String expdata = (String) body.get("expdata");
		
		return new IntegrationInstructionDTO(integrationParameters, odeModel, expdata);
	}
	
}
