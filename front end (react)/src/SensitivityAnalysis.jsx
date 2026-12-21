import {useState} from 'react';
import {Header} from './Header.jsx';
import { apiurl } from './App.jsx';

export function SensitivityAnalysis({odemodel, integrationParams, expData, setErrorMessage, setGraphData}) {
  const [visible, setVisible] = useState(true);
  const firstConst = odemodel.constants.find(Boolean);
  const first = (firstConst === null || firstConst === undefined)? null : firstConst.varName;

  const [selectedConstant, setSelectedConstant] = useState(first);


  function sensitivity() {
    let body = {
      integrationParams: integrationParams,
      model: odemodel,
      expdata: expData
    };

    let selConstant = document.getElementById('sensitivityAnalysisConstantSelector').value;

    try {
      fetch(apiurl + "integrate/" + selConstant, {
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
      console.log("error 2");
    }
  }

  let rows = [];
  for (let constant in odemodel.constants) {
    rows.push(<option key={constant} value={odemodel.constants[constant].varName}>{odemodel.constants[constant].varName} </option>);
  }

  return (
    <div>
      <Header title="Sensitivity analysis" visible={visible} setVisible={setVisible} displayClass="header2" />
        {visible ? 
        
          <div className="content2">
            <p>
              <b>Sensitivity analysis:</b>
            </p>
            <p>Perform sensitivity analysis. 
              Integrate model using provided model constant values. Selected constant will be varied at 50%, 75%, 100%, 125% and 150% of its value entered under model constants.</p>
            <p>
            <label>
              <span>Select constant for sensitivity analysis: </span>
              <select id="sensitivityAnalysisConstantSelector" value={selectedConstant} onChange={e =>setSelectedConstant(e.target.value)}>
                {rows}
              </select>
            </label>
            </p>
            <div className="intbutton">
              <p>
                <input type="button" value="Perform sensitivity analysis" onClick={sensitivity} />
              </p>
              
            </div>
          </div>
        : <></>
        }
    </div>        
  );
}