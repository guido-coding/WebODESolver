package nl.guidobreuer.webodesolver.model;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicReference;

import equationparser.InvalidEquationException;
import nl.guidobreuer.webodesolver.dto.input.ODEEquationDTO;
import nl.guidobreuer.webodesolver.dto.input.ODEModelDTO;
import nl.guidobreuer.webodesolver.exception.InvalidInputException;
import nl.guidobreuer.webodesolver.exception.NaNResultException;

public class ODEModel {
	
	private final String dependentVar;
	private final String depVarUoM;
	private final List<String> independentVars;
	private final List<ODEEquation> equations;
	private final Map<String, Double> initialValues;
	private final Map<String, Boolean> allowsNegative;
	private final Map<String, Double> constants;
	private final Map<String, String> constantsUoM;

	/**
	 * 
	 * Constructs ODEModel from a ODEModelDTO.
	 * 
	 * 
	 * @param modelDTO
	 * @throws InvalidEquationException in case the provided equation is not a valid mathematical expression.
	 * @throws InvalidInputException in case of duplicate model variables or constants
	 * @throws IllegalArgumentException in case of non numeric constant values.
	 */
	public ODEModel(ODEModelDTO modelDTO) throws InvalidEquationException, InvalidInputException {
		dependentVar = modelDTO.dependentVar();
		depVarUoM = modelDTO.uom();
		equations = new ArrayList<ODEEquation>();
		initialValues = new HashMap<String, Double>();
		independentVars = new ArrayList<String>();
		allowsNegative = new HashMap<String, Boolean>();
		constants = new HashMap<String, Double>();
		constantsUoM = new HashMap<String, String>();
		
		Set<String> possibleDuplicates = new HashSet<String>();
		possibleDuplicates.add(dependentVar);
		for (ODEEquationDTO eq : modelDTO.equations()) {
			if (!possibleDuplicates.add(eq.variable())) throw new InvalidInputException("Duplicate entries for model variable: " + eq.variable()); 
			
			equations.add(new ODEEquation(eq));
			independentVars.add(eq.variable());
			initialValues.put(eq.variable(), Double.parseDouble(eq.initialValue()));
			allowsNegative.put(eq.variable(), eq.allownegative());
		}
		
		
		possibleDuplicates.clear();
		for (Map<String, Object> constant : modelDTO.constants()) {
			
			if (constant == null) continue;
			
			if (!possibleDuplicates.add(constant.get("varName").toString())) throw new InvalidInputException("Duplicate entries for constant: " + constant.get("varName").toString()); 
			
			Object valueObject = constant.get("varValue");
			double value;
			if (valueObject instanceof String) {
				value = Double.parseDouble((String)valueObject);
			} else if (valueObject instanceof Double) {
				value = ((Double) valueObject).doubleValue();
			} else if (valueObject instanceof Integer) {
				value = ((Integer) valueObject).doubleValue();
			} else {
				throw new IllegalArgumentException("Invalid constant");
			}
			
			
			Object uom = constant.get("uom");
			
			constants.put(
					constant.get("varName").toString(), 
					value);
			constantsUoM.put(
					constant.get("varName").toString(), 
					uom == null ? "" : uom.toString());
		}
		
	}

	public String getDependentVar() {
		return dependentVar;
	}
	
	public List<String> getIndependentVars() {
		return independentVars;
	}

	public List<ODEEquation> getEquations() {
		return equations;
	}

	public Map<String, Double> getInitialValues() {
		return initialValues;
	}
	
	/**
	 * 
	 * solve the equations (calculate differentials) for each independent variable. 
	 * 
	 * @param parameterValues
	 * @return a map containing key value pairs for each independent variable. The independent variable names are used as keys and the calculated differentials are used as values.
	 * @throws InvalidEquationException
	 * @throws NaNResultException
	 */
	public Map<String, Double> solveEquations(Map<String, Double> parameterValues) throws InvalidEquationException, NaNResultException {
		final Map<String, Double> inputValues = new HashMap<String, Double>();
		inputValues.putAll(parameterValues);
		inputValues.putAll(constants);
		
		final Map<String, Double> result = new ConcurrentHashMap<String, Double>();
		
		for (ODEEquation eq : equations) {
			result.put(eq.getVariable(), eq.solveEquation(inputValues));
		}
		
		return result;
	}
	
	public boolean isAllowedNegative(String variable) {
		return allowsNegative.get(variable).booleanValue();
	}
	
	public double getConstantValue(String constant) {
		Double val = constants.get(constant);
		if (val == null) throw new IllegalArgumentException("Constant does not exist");
		return val.doubleValue();
	}
	
	/**
	 * Sets a new value to constant
	 * @param constant
	 * @param value
	 * @return the previously associated value of the constant.
	 */
	public double setConstantValue(String constant, double value) {
		return constants.put(constant, value);
	}

	public String getDepVarUoM() {
		return depVarUoM;
	}
	
	public String getConstantUoM(String constant) {
		return constantsUoM.get(constant);
	}
	
	public String getVariableUoM(String variable) {
		for (ODEEquation eq : equations) {
			if (eq.getVariable().equals(variable)) {
				return eq.getUoM();
			}
		}
		return "";
	}
	
}


