package nl.guidobreuer.webodesolver.dto.output;

import java.util.List;
import java.util.Map;

/**
 * DTO is used as output
 */
public record ParamEstimationDTO(List<GraphDTO> graphdata, Map<String, Double> estimatedParams) {

	
	/*
	private final List<GraphDTO> graphdata;
	private final Map<String, Double> estimatedParams;
	


	public ParamEstimationDTO(List<GraphDTO> graphdata, Map<String, Double> estimatedParams) {
		this.graphdata = graphdata;
		this.estimatedParams = estimatedParams;
	}
	
	public List<GraphDTO> getGraphdata() {
		return graphdata;
	}

	public Map<String, Double> getEstimatedParams() {
		return estimatedParams;
	}
	*/
	
}
