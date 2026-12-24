package nl.guidobreuer.webodesolver.model.integrationalgorithms;

import java.util.Map;

import equationparser.InvalidEquationException;
import nl.guidobreuer.webodesolver.exception.NaNResultException;
import nl.guidobreuer.webodesolver.model.ODEModel;

public interface IntegrationAlgorithm {
	
	public Map<String, Double> getDifferentials(ODEModel model, Map<String, Double> values, double stepsize) throws InvalidEquationException, NaNResultException ;

	
	public static IntegrationAlgorithm getAlgorithm(String algorithm) {
		switch(algorithm) {
		case "RK4": return new RK4();
		case "Euler": return new Euler();
		default: return new RK4();
		}
	}
	
}
