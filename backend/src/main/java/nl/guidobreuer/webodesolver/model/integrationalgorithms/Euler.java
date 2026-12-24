package nl.guidobreuer.webodesolver.model.integrationalgorithms;

import java.util.Map;

import equationparser.InvalidEquationException;
import nl.guidobreuer.webodesolver.exception.NaNResultException;
import nl.guidobreuer.webodesolver.model.ODEModel;

class Euler implements IntegrationAlgorithm {

	@Override
	public Map<String, Double> getDifferentials(ODEModel model, Map<String, Double> values, double stepsize) throws InvalidEquationException, NaNResultException {
		return model.solveEquations(values);
	}

}
