import './App.css';
import {Examples} from './Examples.jsx';
import {ODEModel} from './ODEModel.jsx';
import {Constants} from './ODEModel.jsx';
import {Graph} from './Graph.jsx';
import {Data} from './Data.jsx';
import { Integrator } from './Integrator.jsx';
import { initOdeModel } from './InitialState.jsx';
import { initialIntegrationParams } from './InitialState.jsx';
import {useState} from 'react';


//export const apiurl = "http://localhost:8080/";
//export const apiurl = "https://apps.guidobreuer.nl/odesolverapi/"
export const apiurl = document.getElementById("odesolveapi").value;

//export const imageapiurl = "http://localhost:8081/";
//export const imageapiurl = "https://apps.guidobreuer.nl/api/";
export const imageapiurl = document.getElementById("imageapi").value;


function App() {
  const [odemodel, setOdemodel] = useState(initOdeModel);
  const [integrationParams, setIntegrationParams] = useState(initialIntegrationParams);
  const [graphData, setGraphData] = useState([]);
  const [errorMessage, setErrorMessage] = useState(null);
  const [expData, setExpData] = useState("");

  return (
    <div>
      <ErrorMessage errorMessage={errorMessage} setErrorMessage={setErrorMessage} />
      <Examples odemodel={odemodel} setOdemodel={setOdemodel} integrationParams={integrationParams} setIntegrationParams={setIntegrationParams} expData={expData} setExpData={setExpData} />
      <Data expData={expData} setExpData={setExpData} odemodel={odemodel} integrationParams={integrationParams} setErrorMessage={setErrorMessage} setGraphData={setGraphData} />
      <ODEModel odemodel={odemodel} setOdemodel={setOdemodel} />
      <Constants odemodel={odemodel} setOdemodel={setOdemodel} />
      <Integrator integrationParams={integrationParams} setIntegrationParams={setIntegrationParams} odemodel={odemodel} setOdemodel={setOdemodel} setGraphData={setGraphData} expData={expData} setErrorMessage={setErrorMessage} />
      <Graph graphData={graphData} />
    </div>
  );
  
}

function ErrorMessage({errorMessage, setErrorMessage}) {

  function reset(e) {
    e.preventDefault();
    setErrorMessage(null);
  }

  return (
    <>
    {
     (errorMessage != null) ?
      <div className="error">
        <p>
          <span>
            <b><u>Error:</u></b> {errorMessage}
          </span>
          <span>
            |
          </span>
          <span>
            <a href="#" onClick={reset} >X</a>
          </span>
        </p>
      </div>
      :
        <></>
      
    }
    </>
  );
}

export default App;