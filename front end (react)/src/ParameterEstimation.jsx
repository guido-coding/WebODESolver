import {useState} from 'react';
import {Header} from './Header.jsx';
import { apiurl } from './App.jsx';

export function ParameterEstimation({odemodel, setOdemodel, integrationParams, expData, setErrorMessage, setGraphData}) {

  const [optAlgo, setOptAlgo] = useState("gradientdescent");
  const [visible, setVisible] = useState(true);

  function updateAlgo(e) {
    setOptAlgo(e.target.value);
  }

  function estimateParameters() {
    let body = {
      integrationParams: integrationParams,
      model: odemodel,
      expdata: expData,
      optimizationalgorithm: optAlgo
    };

    //console.log(JSON.stringify(body));

    try {
      fetch(apiurl + "estimateparams", {
        method: "POST",  
        headers: {
          'Accept': 'application/json',
          'Content-Type': 'application/json',
        },
        body: JSON.stringify(body)
      })
      .then(response => {
        if (!response.ok) { 
          return response.text().then(err => Promise.reject(err));
        } else {
          return response.json();
        }
      })
      .then(data => {
        setGraphData(data.graphdata);
        updateParams(data.estimatedParams);
        setErrorMessage(null);
        const element = document.getElementById('graphpanel');
        element?.scrollIntoView({behavior: 'smooth'});         
      })
      .catch((error) => {;
        setErrorMessage(error.toString());
      });
      
    } catch(e) {
      console.log("error 2");
    }
  }

    
  function updateParams(params) {

    let odemodelTemp = {...odemodel};
    
    //console.log(params);
    for (let param in params) {
      for (let constant in odemodel.constants) {
        if (odemodel.constants[constant].varName === param) {
          //console.log("name: " + param);
          //console.log("value: " + params[param]);
          odemodelTemp.constants[constant].varValue = params[param];
        }
      }
    }
    
    setOdemodel(odemodelTemp);

  }


  let paramEstRows = [];
  for (let constant in odemodel.constants) {
    paramEstRows.push(<EstimateParamInput key={constant} id={constant} constant={odemodel.constants[constant]} odemodel={odemodel} setOdemodel={setOdemodel} />);
  }

  return (
    <div>
      <Header title="Parameter estimation" visible={visible} setVisible={setVisible} displayClass="header2" />
        {visible ? 
        <div className="content2">
          <div>
            <p>
              <b>Parameter estimation:</b>  
            </p>
            <p>Estimate values for model constants (parameters) within the range provided below:</p>
              {paramEstRows}
            <p>
              <label>
              <span>Select optimization algorithm: </span>
              <span>
                <select value={optAlgo} onChange={updateAlgo} >
                  <option value="gradientdescent">Gradient descent</option>
                  <option value="montecarlo">Monte Carlo</option>
                </select>
              </span>
              </label>
            </p>
            <p>
              <u><b>Tip:</b></u> Use Monte-Carlo algorithm in case many local minima exist and initial values might be far from target values.
              Use Gradient Descent to converge towards nearest minimum. Gradient descent uses step sizes of 0.005 * the range between max and min. 
              Once a solution is found, narrow down the min and max values (range) to find more accurate solutions.
            </p>
          </div>
          <div className="intbutton">
            <p>
              <input type="button" value="Perform parameter estimation" onClick={estimateParameters} />
            </p>
          </div>
        </div>
        : <></>
        }
    </div>
  );
}

function EstimateParamInput({id, constant, odemodel, setOdemodel}) {


  function changeMin(e) {
    let odemodelTemp = {...odemodel};
    odemodelTemp.constants[id].min = e.target.value;
    setOdemodel(odemodelTemp);
  }

  function changeMax(e) {
    let odemodelTemp = {...odemodel};
    odemodelTemp.constants[id].max = e.target.value;
    setOdemodel(odemodelTemp);
  }

  function updateInclude(e) {
    let odemodelTemp = {...odemodel};
    odemodelTemp.constants[id].include = e.target.checked;
    setOdemodel(odemodelTemp);
    //console.log(JSON.stringify(odemodel));
  }


  return(
    <p>
      <span>Constant: </span>
      <span style={{"minWidth": "100px", display: 'inline-block'}}><b>{constant.varName}</b></span>
      {
        ("uom" in constant && (constant.uom !== null || constant.uom !== "" || constant.uom !== undefined)) ?
          <span style={{"minWidth": "120px", display: 'inline-block'}}>(value: {constant.varValue} {constant.uom})</span>
        :
          <span style={{"minWidth": "120px", display: 'inline-block'}}>(value: {constant.varValue})</span>
      }
      
      <span> </span>
      <label>
        <span>Min: </span>
        {
          (("min" in constant)) ? 
            <span><input type="number" value={constant.min} onChange={changeMin} /></span>
           : 
            <span><input type="number" value={constant.varValue * 0.5} onChange={changeMin} /></span>
        }
      </label>
      <span> </span>
      <span>
        <label>
          <span>Max: </span>
          {
            (("max" in constant)) ? 
              <span><input type="number" value={constant.max} onChange={changeMax} /></span>
            : 
              <span><input type="number" value={constant.varValue * 2} onChange={changeMax} /></span>
          }        
        </label>
      </span>
      <span style={{"minWidth": "35px", display: 'inline-block'}}>
        {constant.uom}  
      </span>    
      <span>
        <label>
          {
          ("include" in constant) ?
          <input type="checkbox" checked={constant.include} onChange={updateInclude} />
          :
          <input type="checkbox" checked={true} onChange={updateInclude} />
          }
          Include in parameter estimation
        </label>
      </span>
    </p>
  );
}
