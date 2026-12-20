import {useState} from 'react';
import {Header} from './Header.jsx';
import { apiurl } from './App.jsx';
import { imageapiurl } from './App.jsx';

export function SensitivityAnalysis2D({odemodel, integrationParams, expData, setErrorMessage}) {
  const [visible, setVisible] = useState(true);
  const firstConst = odemodel.constants.find(Boolean);
  const first = (firstConst === null || firstConst === undefined)? null : firstConst.varName;

  const [selectedConstant1, setSelectedConstant1] = useState(first);
  const [selectedConstant2, setSelectedConstant2] = useState(first);  

  const firstVar = odemodel.equations.find(Boolean);
  const firstVar2 = (firstVar === null || firstVar === undefined) ? null : firstVar.variable;
  const [selectedVariable, setSelectedVariable] = useState(firstVar2);

  const [result, setResult] = useState(null);

  function sensitivity() {
    let body = {
      integrationParams: integrationParams,
      model: odemodel,
      expdata: expData
    };

    let selConstant1 = document.getElementById('sensitivityAnalysisConstantSelector2D1').value;
    let selConstant2 = document.getElementById('sensitivityAnalysisConstantSelector2D2').value;
    let selVariable = document.getElementById('sensitivityAnalysisVariableSelector2D').value;

    let url = apiurl + "integrate2d/" + selConstant1 + "/" + selConstant2 + "/" + selVariable;

    try {
      fetch(url, {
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
      .then(response => {

        let zmin = response[0][0].z;
        let zmax = zmin;
        for (let x=0; x<response.length; x++) {
          for (let y=0; y<response[x].length; y++) {
            if (response[x][y].z < zmin) {
              zmin = response[x][y].z;
            }
            if (response[x][y].z > zmax) {
              zmax = response[x][y].z;
            }
          }
        }
        let range = zmax - zmin;
        let scaling = 10/range;

        let imageReq = {
          rotation: 0.75,
          vrot: 0.4,
          zoom: 150,
          width: 700,
          height: 700,
          minX: odemodel.constants.find((element) => element.varName === selConstant1).varValue * 0.5,
          minY: odemodel.constants.find((element) => element.varName === selConstant2).varValue * 0.5,
          minZ: 0,
          maxX: odemodel.constants.find((element) => element.varName === selConstant1).varValue * 1.5,
          maxY: odemodel.constants.find((element) => element.varName === selConstant2).varValue * 1.5,
          maxZ: 10,
          autoAdjustZ: true,
          scalingFactorZ: scaling,
          showAxis: true,
          showGrid: true,
          showLabels: true,
          transparency: 150,
          yOffset: odemodel.constants.find((element) => element.varName === selConstant2).varValue,
          xOffset: odemodel.constants.find((element) => element.varName === selConstant1).varValue,
          zOffset: zmin,
          steps: 10,
          xlabel: selConstant1,
          ylabel: selConstant2,
          zlabel: selVariable,
          data: response
        };

        fetch(imageapiurl + "customdataimage", {
          method: "POST",  
          headers: {
            'Accept': 'application/json',
            'Content-Type': 'application/json',
          },
          body: JSON.stringify(imageReq)
        })
        .then(response => {
          if (!response.ok) { 
            return response.text().then(err => Promise.reject(response.status + ": " + response.statusText + " | "  + err.substring(0,50)));
          } else {
            return response.text();
          }
        })
        .then(retrievekey => {
          document.getElementById('imagedestination').innerHTML = "<img src='" + imageapiurl + "retrieve/" + retrievekey + "' />";
          setErrorMessage(null);
        })
        .catch((error) => {;
          setErrorMessage(error.toString());
        });   
        setResult(response);     
        setErrorMessage(null);
      })
      .catch((error) => {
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

  let variablerows = [];
  for (let variable in odemodel.equations) {
    variablerows.push(<option key={variable} value={odemodel.equations[variable].variable}>{odemodel.equations[variable].variable}</option>);
  }

  return (
    <div>
      <Header title="Sensitivity analysis 2D" visible={visible} setVisible={setVisible} displayClass="header2" />
      {visible ? 
      
        <div className="content2">
          <p>
              <b>Sensitivity analysis 2D:</b>
          </p>
            <p>Perform sensitivity analysis. 
              Integrate model using provided model constant values. Selected constant will be varied at 50%, 75%, 100%, 125% and 150% of its value entered under model constants.</p>
            <p>
            <label>
              <span>Select constant 1 for sensitivity analysis: </span>
              <select id="sensitivityAnalysisConstantSelector2D1" value={selectedConstant1} onChange={e =>setSelectedConstant1(e.target.value)}>
                {rows}
              </select>
            </label>  
            </p>
            <p>
            <label>
              <span>Select constant 2 for sensitivity analysis: </span>
              <select id="sensitivityAnalysisConstantSelector2D2" value={selectedConstant2} onChange={e =>setSelectedConstant2(e.target.value)}>
                {rows}
              </select>
            </label>             
            </p> 
            <p>
            <label>
              <span>Select result variable for sensitivity analysis: </span>
              <select id="sensitivityAnalysisVariableSelector2D" value={selectedVariable} onChange={e =>setSelectedVariable(e.target.value)}>
                {variablerows}
              </select>
            </label>             
            </p> 
            {(result === null) ? <></> : <p><b>Result:</b></p>}
            <p><span id="imagedestination"></span></p>
            <Table tabledata={result} var1={selectedConstant1} var2={selectedConstant2} />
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

function Table({tabledata, var1, var2}) {

  if (tabledata === null) {
    return (
      <></>
    );
  }

  let rows = [];
  let columns = [];
  for (let j=0; j<tabledata[0].length; j++) {
    columns.push(
      <th key={j}>
        {var2}={tabledata[0][j].y.toFixed(3)}
      </th>
    );
  }
  rows.push(
    <tr key="header">
      <th></th>
      {columns}
    </tr>
  );

  for (let i=0; i<tabledata.length; i++) {
    let columns = [];
    columns.push(
      <th key="header">
        {var1}={tabledata[i][0].x.toFixed(3)}
      </th>
    );
    for (let j=0; j<tabledata[i].length; j++) {
      columns.push(
        <td key={j}>
          {tabledata[i][j].z.toFixed(3)}
        </td>
      );
    }

    rows.push(
      <tr key={i}>
        {columns}
      </tr>
    );

  }

  return (
    <span className="tab">
    <table key="table">
      <tbody>
        {rows}
      </tbody>
    </table>
    </span>
  );

}

