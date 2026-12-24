package nl.guidobreuer.webodesolver.model;

import java.util.Map;

import equationparser.EquationParser;
import equationparser.InvalidEquationException;
import nl.guidobreuer.webodesolver.dto.input.ODEEquationDTO;
import nl.guidobreuer.webodesolver.exception.NaNResultException;

class ODEEquation {
	
	private final String variable;
	private final String equationText;
	private final EquationParser equation;
	private final boolean allowNegative;
	private final String uom;
	
	/**
	 * 
	 * @param eq
	 * @throws InvalidEquationException in case the provided equation is not a valid mathematical expression.
	 */
	ODEEquation(ODEEquationDTO eq) throws InvalidEquationException {
		variable = eq.variable();
		equationText = eq.equation();
		equation = new EquationParser(equationText);
		allowNegative = eq.allownegative();
		uom = eq.uom();
	}

	String getVariable() {
		return variable;
	}

	EquationParser getEquation() {
		return equation;
	}
	
	double solveEquation(Map<String, Double> parameterValues) throws InvalidEquationException, NaNResultException {
		double value = equation.resolveEquation(parameterValues);
		if (Double.isFinite(value)) {
			return value;
		} else {
			throw new NaNResultException("naN encountered");
		}
	}
	
	boolean allowsNegative() {
		return allowNegative;
	}

	String getUoM() {
		return uom;
	}
	
}