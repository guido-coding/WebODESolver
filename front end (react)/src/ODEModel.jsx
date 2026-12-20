import {useState} from 'react';
import {Header} from './Header.jsx';

export function ODEModel({odemodel, setOdemodel}) {

  function add() {
    let odemodelTemp = {...odemodel};
    
    odemodelTemp.equations.push({variable: "y" + (odemodelTemp.equations.length+1),  equation: "", initialValue: "0", allownegative: true});
    setOdemodel(odemodelTemp);
  }

  function changeDepVar(e) {
    let odemodelTemp = {...odemodel};
    odemodelTemp.dependentVar = e.target.value;
    setOdemodel(odemodelTemp);
  }

  function changeUoM(e) {
    let odemodelTemp = {...odemodel};
    odemodelTemp.uom = e.target.value;
    setOdemodel(odemodelTemp);
  }

  let rows = [];
  for (let equation in odemodel.equations) {
    rows.push(<Equation key={equation} id={equation} equation={odemodel.equations[equation]} odemodel={odemodel} setOdemodel={setOdemodel} />);
  }

  const [visible, setVisible] = useState(true);

  return (
    <div className="box">
      <Header title="Model" visible={visible} setVisible={setVisible} displayClass="header" />  
      {visible ?   
        <div className="content">
          <div>
            <p><b>Enter model equations:</b></p>
            <ul>
              <li>Enter dependent variable to be used for integration.</li>
              <li>
                Enter model variables. Variable names are case-sensitive, cannot contain whitespaces (" "), and cannot start with a number.
              </li>
              <li>
                Type equations using the specified variable names (Model) or constant names (Model constants). 
                More equations can be added and equations can be removed.
                Valid operators are: +, -, *, /, ^, (, ), sin, cos, tan, mod, sqrt, log.
              </li>
              <li>
                Enter initial values that should be used for integration.
              </li>
              <li>Select if negative values are allowed for each variable.</li>
            </ul>
            <hr />
          </div>
          <div>
            <p>
              <span>
                <label>
                  Dependent variable: <input type="text" size="6" value={odemodel.dependentVar} onChange={changeDepVar} />
                </label>
              </span>
              <span>
                <label>
                  Unit of measure: 
                  {
                    ("uom" in odemodel) ?
                      <input type="text" size="6" value={odemodel.uom} onChange={changeUoM} />
                    :
                      <input type="text" size="6" value="" onChange={changeUoM} />
                  }
                </label>
              </span>
            </p>
          </div>
          <div>
            {rows}
          </div>
          <div className="button">
            <span><input type="button" value="Add equation" onClick={add} /></span>
          </div>
        </div>  
        : <></>
      }
    </div>
  );
}




function Equation({id, equation, odemodel, setOdemodel}) {

  function deleteEntry() {
    let odemodelTemp = {...odemodel};
    delete odemodelTemp.equations[id];
    setOdemodel(odemodelTemp);
  }

  function changeVariable(e) {
    let odemodelTemp = {...odemodel};
    odemodelTemp.equations[id].variable = e.target.value;
    setOdemodel(odemodelTemp);
  }

  function changeEquation(e) {
    let odemodelTemp = {...odemodel};
    odemodelTemp.equations[id].equation = e.target.value;
    setOdemodel(odemodelTemp);
  }

  function changeInitValue(e) {
    let odemodelTemp = {...odemodel};
    odemodelTemp.equations[id].initialValue = e.target.value;
    setOdemodel(odemodelTemp);
  }

  function changeAllowNegative(e) {
    let odemodelTemp = {...odemodel};
    odemodelTemp.equations[id].allownegative = e.target.checked;
    setOdemodel(odemodelTemp);
  }

  function changeUoM(e) {
    let odemodelTemp = {...odemodel};
    odemodelTemp.equations[id].uom = e.target.value;
    setOdemodel(odemodelTemp);
  }


  return (
    <div className="equationPanel">
      <div className="equationInput">
        <p>
          <span><label>Variable name: <input type="text" size="9" value={equation.variable} onChange={changeVariable} /></label></span>   
          <span><label>Initial value: <input type="number" size="3" value={equation.initialValue} onChange={changeInitValue} /></label></span>
          {
            ("uom" in equation) ?
              <span><label>Unit of measure: <input type="text" size="4" value={equation.uom} onChange={changeUoM} /></label></span>
            :
              <span><label>Unit of measure: <input type="text" size="4" value="" onChange={changeUoM} /></label></span>
          }
          <span><label><input type="checkbox" checked={equation.allownegative} onChange={changeAllowNegative} /> Allow negative values</label></span>
        </p>
        <p>
          <span style={{minWidth: 150, display: 'inline-block', textAlign: 'left'}}>
            <label><sup>d<b><i>{equation.variable}</i></b></sup>&frasl;<sub>d<i><b>{odemodel.dependentVar}</b></i></sub> = </label>
          </span>
          <span>
            <input type="text" size="80" value={equation.equation} onChange={changeEquation} />
          </span>
          <span>
            (<sup>{equation.uom}</sup>/<sub>{odemodel.uom}</sub>)
          </span>
        </p>
      </div>
      <div className="equationButton">
          <input type="button" value="delete" onClick={deleteEntry} />
      </div>
    </div>
  );
}

export function Constants({odemodel, setOdemodel}) {

  const [visible, setVisible] = useState(true);

  function add() {
    let odemodelTemp = {...odemodel};
    odemodelTemp.constants.push({varName: "k" + (odemodelTemp.constants.length+1), varValue: 1.0});
    setOdemodel(odemodelTemp);
  }

  let rows = [];

  for (let constant in odemodel.constants) {
    rows.push(<Constant key={constant} id={constant} constant={odemodel.constants[constant]} odemodel={odemodel} setOdemodel={setOdemodel} />);
  }

  return (
    <div className="box">
      <Header title="Model constants" visible={visible} setVisible={setVisible} displayClass="header" />
      {visible ? 
        <div className="content">
          <div>
            <p><b>Enter model constants:</b></p>
            <p>Enter model constants and their values. Constant names are case-sensitive, cannot contain whitespaces (" "), and cannot start with a number.</p>
            <hr />
          </div>
          <div>
            {rows}
          </div>
          <div className="button">
            <p>
              <span><input type="button" value="Add constant" onClick={add} /></span>
            </p>
          </div>
        </div>

        : <></>}
    </div>
  );
}

function Constant({id, constant, odemodel, setOdemodel}) {

  function deleteEntry() {
    let odemodelTemp = {...odemodel};
    delete odemodelTemp.constants[id];
    setOdemodel(odemodelTemp);
  }

  function changeVarName(e) {
    let odemodelTemp = {...odemodel};
    odemodelTemp.constants[id].varName = e.target.value;
    setOdemodel(odemodelTemp);
  }

  function changeVarValue(e) {
    let odemodelTemp = {...odemodel};
    odemodelTemp.constants[id].varValue = e.target.value;
    setOdemodel(odemodelTemp);
  }

  function changeUoM(e) {
    let odemodelTemp = {...odemodel};
    odemodelTemp.constants[id].uom = e.target.value;
    setOdemodel(odemodelTemp);
  }

  return(
    <p>
      <span><label>Constant name: 
        <input type="text" value={constant.varName} onChange={changeVarName} /></label></span>
      <span><label>Constant value: 
      <input type="number" value={constant.varValue} onChange={changeVarValue} /></label></span>
      <span>
        <label>
          Unit of measure:

          {(("uom" in constant)) ? 
            <input type="text" size="4" value={constant.uom} onChange={changeUoM} />
          :
            <input type="text" size="4" value="" onChange={changeUoM} />
          } 
        </label>
      </span>
      <span><input type="button" value="Delete constant" onClick={deleteEntry} /></span>
    </p>
  );
}