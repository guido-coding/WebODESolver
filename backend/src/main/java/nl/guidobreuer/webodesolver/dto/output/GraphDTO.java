package nl.guidobreuer.webodesolver.dto.output;

import java.util.List;


/**
 * DTO is used as output.
 * <p>
 * Each GraphDTO represents a single independent variable. A list of GraphDTO Objects should be returned to the requester.
 * A list is created where each dataset (for example different integration runs using different parameters). Each entry contains a DatasetDTO. This contains information about how to render the data
 * and a list containing all datapoints where each datapoint is represented by a GraphPointDTO. 
 * Information about how to display axis is stored in a OptionsDTO Object. The independent variable name is stored in the variable String.
 * <p>
 * GraphDTO contains the following data:
 * <ul>
 *  <li> List&lt;DatasetDTO&gt; datasets, a list where each entry contains:<br>
 *  <ul>
 *  	<li> String label<br>
 *		<li> String backgroundColor<br>
 *		<li> String borderColor<br>
 *		<li> boolean showLine<br>
 *		<li> int pointRadius<br>
 *		<li> List&lt;GraphPointDTO&gt; data, a list where each entry contains:<br>
 *		<ul>
 *			<li> double x<br>
 *			<li> double y<br>
 *		</ul>
 *	</ul>
 *	<li> OptionsDTO options<br>
 *	<ul>
 *		<li>boolean maintainAspectRatio
 *		<li>ScalesDTO scales
 *		<ul>
 *			<li>Axis x, Axis y
 *			<ul>
 *				<li>Title title
 *				<ul>
 *					<li>boolean display
 *					<li>String text
 *				</ul>
 *			</ul>
 *		</ul>
 *	</ul>
 *	<li> String variable<br>
 *	</ul>
 * 
 */
public record GraphDTO(
		List<DatasetDTO> datasets,
		OptionsDTO options,
		String variable) {
	
	
	/*
	private final List<DatasetDTO> datasets;
	private final OptionsDTO options;
	private final String variable;
	
	public GraphDTO(
			List<DatasetDTO> datasets,
			OptionsDTO options,
			String variable) {
		
		this.datasets = datasets;
		this.options = options;
		this.variable = variable;
	}

	public List<DatasetDTO> getDatasets() {
		return datasets;
	}

	public OptionsDTO getOptions() {
		return options;
	}
	
	public String getVariable() {
		return variable;
	}
	
	*/
	
}
