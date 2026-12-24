package nl.guidobreuer.webodesolver.model;

import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;

import equationparser.InvalidEquationException;
import nl.guidobreuer.webodesolver.exception.NaNResultException;
import nl.guidobreuer.webodesolver.model.integrationalgorithms.IntegrationAlgorithm;

public class Integrator {
	
	private static final long MAX_DURATION = 2000; //ms
	
	private final IntegrationAlgorithm algorithm;
	
	public Integrator() {
		this(IntegrationAlgorithm.getAlgorithm("RK4"));
	}
	
	public Integrator(IntegrationAlgorithm algorithm) {
		this.algorithm = algorithm;
	}
	
	/**
	 * 
	 * @param algorithm possible options: "RK4" and "Euler".
	 */
	public Integrator(String algorithm) {
		this(IntegrationAlgorithm.getAlgorithm(algorithm));
	}
	

	
	private static final int ADJUSTMENT_FACTOR_UP = 2;
	private static final int ADJUSTMENT_FACTOR_DOWN = 4;
	private static final int MAX_ADJUSTMENT_COUNTER = 10;
	
	/**
	 * 
	 * @param start
	 * @param end
	 * @param stepsize
	 * @param model
	 * @return a List of Map objects in which each Map object represents an integration step (e.g. timepoint). Each Map object (integration step) contains a key/value pair for each independent variable and for the dependent variable. The name of the variable is used as the key.
	 * @throws InvalidEquationException in case an invalid mathematical expression is provided.
	 */
	public List<Map<String, Double>> integrate(double start, double end, double stepsize, ODEModel model) throws InvalidEquationException {
		
		long startTime = System.currentTimeMillis();
		
		//set initial values
		Map<String, Double> initialValues = new HashMap<>();
		initialValues.putAll(model.getInitialValues());
		initialValues.put(model.getDependentVar(), start);
		LinkedList<Map<String, Double>> result = new LinkedList<>();
		result.add(initialValues);
		
		//setup for integration to next step
		Map<String, Double> nextResult = new HashMap<String, Double>();
		double t = start+stepsize;
		double currentStepsize = stepsize;
		int adjustmentCounter = 0;
		@SuppressWarnings("unused")
		int rejected = 0;
		while (t <= end) {
			
			//abort if maximum duration is exceeded.
			if (System.currentTimeMillis() - startTime >= MAX_DURATION) {
				System.err.println("Integration aborted because max duration is exceeded.");
				break;
			}
			
			boolean nonAllowedNegativeDetected = false;
			
			//integrate
			try {
				Map<String, Double> differentials = algorithm.getDifferentials(model, result.getLast(), currentStepsize);
				
				//calculate next timepoint
				for (String var : differentials.keySet()) {
					
					double resultvalue = result.getLast().get(var).doubleValue() + differentials.get(var)*currentStepsize;
					if (resultvalue < 0 && !model.isAllowedNegative(var)) {
						nonAllowedNegativeDetected = true;
	
						break;
					}
					
					nextResult.put(var, resultvalue);
				}
			} catch(NaNResultException nan) {
				System.err.println("Integration aborted");
				break;
			}
			
			if (nonAllowedNegativeDetected) {
				//reject result and recalculate using smaller step size if a non allowed negative value is found
				nextResult.clear();
				currentStepsize = currentStepsize / ADJUSTMENT_FACTOR_DOWN;
				rejected++;
				continue;
			} 
			
			//add results
			Map<String, Double> timepoint = new HashMap<String, Double>();
			timepoint.putAll(nextResult);
			timepoint.put(model.getDependentVar(), t);
			result.add(timepoint);
			nextResult.clear();
			t += currentStepsize;
			
			
			//adjust stepsize back up
			if (currentStepsize < stepsize) {	
				adjustmentCounter++;
				if (adjustmentCounter > MAX_ADJUSTMENT_COUNTER) {					
					currentStepsize = currentStepsize * ADJUSTMENT_FACTOR_UP;
					if (currentStepsize > stepsize) currentStepsize = stepsize;
					adjustmentCounter = 0;
				}
			}
			
		}
		//System.out.println("Total rejected " + rejected);
		return result;
	}

}
