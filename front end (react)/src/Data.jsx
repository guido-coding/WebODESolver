import {Header} from './Header.jsx';
import {useState} from 'react';
import { apiurl } from './App.jsx';

export function Data({expData, setExpData, odemodel, integrationParams, setErrorMessage, setGraphData}) {
  const [visible, setVisible] = useState(true);

  function showData() {
    let body = {
      integrationParams: integrationParams,
      model: odemodel,
      expdata: expData
    };

    //console.log(body);

    try {
      fetch(apiurl + "plotuserdata", {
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

  const eq = odemodel.equations.find(Boolean);
  const variable = (eq === null || eq === undefined) ? "y" : eq.variable;

  return (
    <div className="box">
      <Header title="Data" visible={visible} setVisible={setVisible} displayClass="header" />  
      {
        visible ?
        <div className="content">
          
            <p><b>Enter data</b></p>
            <p>Format data as one row per variable. Start with variable name, followed by ":", and then data. Separate each number by a ";".</p>
             <p>For example:</p>
            <p>{odemodel.dependentVar}: 0; 0.5; 1.0; 1.5</p>
            <p>{variable}: 4; 5.5; 7.0; 3.5</p>
            <hr />
            <label>
              <p>Data:</p>
              <p><textarea cols="80" rows="6" placeholder="t: 0; 0.5; 1.0; 1.5&#10;Ra228: 4; 5.5; 7.0; 3.5" value={expData} onChange={e => setExpData(e.target.value)} /></p>
            </label>
            <div className="intbutton">
              <p>
                <input type="button" value="Plot data" onClick={showData} />
              </p>
            </div>
        </div>
        : <></>
      }
    </div>
  );
}