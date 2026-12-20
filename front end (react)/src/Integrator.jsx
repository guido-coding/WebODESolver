import {useState} from 'react';
import {Header} from './Header.jsx';
import { SensitivityAnalysis } from './SensitivityAnalysis.jsx';
import { SensitivityAnalysis2D } from './SensitivityAnalysis2D.jsx';
import { ParameterEstimation } from './ParameterEstimation.jsx';
import { apiurl } from './App.jsx';

export function Integrator({integrationParams, setIntegrationParams, odemodel, setOdemodel, setGraphData, expData, setErrorMessage}) {

  function updateStart(e) {
    let temp = {...integrationParams};
    temp.start = e.target.value;
    setIntegrationParams(temp);
  }

  function updateEnd(e) {
    let temp = {...integrationParams};
    temp.end = e.target.value;
    setIntegrationParams(temp);
  }

  function updateStepsize(e) {
    let temp = {...integrationParams};
    temp.stepsize = e.target.value;
    setIntegrationParams(temp);
  }

  function updateAlgorithm(e) {
    let temp = {...integrationParams};
    temp.algorithm = e.target.value;
    setIntegrationParams(temp);
  }

  const [visible, setVisible] = useState(true);

  return (
    <div className="box">
      <Header title="Integration" visible={visible} setVisible={setVisible} displayClass="header" />
      {visible ? 
      <div className="content">
        <div>
          <p><b>Enter integration range:</b></p>
          <p>
            Integration range and stepsize for <b>{odemodel.dependentVar}</b> and select integration algorithm:
          </p>
          
        </div>
        <div>          
          <p>
            <span><label>Start ({odemodel.dependentVar}): 
            <input type="number" value={integrationParams.start} onChange={updateStart} /></label></span>
            <span><label>End ({odemodel.dependentVar}): 
            <input type="number" value={integrationParams.end} onChange={updateEnd} /></label></span>
            <span><label>Stepsize ({odemodel.dependentVar}): 
            <input type="number" value={integrationParams.stepsize} onChange={updateStepsize} step="0.1" /></label></span>
            <span>{odemodel.uom}</span>
          </p>
          <p>
            <span>
              <label>
                <span>Integration algorithm: </span>
                <select value={integrationParams.algorithm} onChange={updateAlgorithm} >
                  <option value="Euler">Euler</option>
                  <option value="RK4">RK4</option>
                </select>
              </label>
            </span>
          </p>
          <hr />
         </div>

        <div>
          <Integrate odemodel={odemodel} integrationParams={integrationParams} expData={expData} setErrorMessage={setErrorMessage} setGraphData={setGraphData} />
          <hr />
          <SensitivityAnalysis odemodel={odemodel} integrationParams={integrationParams} expData={expData} setErrorMessage={setErrorMessage} setGraphData={setGraphData} /> 
          <hr />
          <SensitivityAnalysis2D odemodel={odemodel} integrationParams={integrationParams} expData={expData} setErrorMessage={setErrorMessage} />           
          <hr />
          <ParameterEstimation odemodel={odemodel} setOdemodel={setOdemodel} integrationParams={integrationParams} expData={expData} setErrorMessage={setErrorMessage} setGraphData={setGraphData} />      
        </div>
      </div>      
    : <></>
    }
    </div>
  );
}



function Integrate({odemodel, integrationParams, expData, setErrorMessage, setGraphData}) {
  const [visible, setVisible] = useState(true);

  function integrate() {
    let body = {
      integrationParams: integrationParams,
      model: odemodel,
      expdata: expData
    };

    try {
      fetch(apiurl + "integrate", {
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
        setGraphData(data);
        setErrorMessage(null);
        const element = document.getElementById('graphpanel');
        element?.scrollIntoView({behavior: 'smooth'}); 
      })
      .catch((error) => {;
          setErrorMessage(error.toString());
      });

    } catch(e) {
      console.log(e);
    }
  }

  return (
    <div>
      <Header title="Integrate" visible={visible} setVisible={setVisible} displayClass="header2" />
        {visible ? 
          <div className="content2">
            <div>
              <p>
                <b>Integrate:</b>
              </p>
              <p>
                Integrate model using provided model constant values.
              </p>
            </div>
            <div className="intbutton"> 
              <p>
                <span><input type="button" value="Integrate model" onClick={integrate} /></span>
              </p>
            </div> 
          </div>
        : <></>
        }
    </div>    
  );
}