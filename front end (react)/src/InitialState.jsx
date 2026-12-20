export const initOdeModel = {
  equations: [
    {
      variable: "Ra228",
      equation: "-1 * Ra228 * k1",
      initialValue: "100",
      allownegative: false,
      uom: "%"
    },
    {
      variable: "Th228",
      equation: "Ra228 * k1 - Th228 * k2",
      initialValue: "0",
      allownegative: false,
      uom: "%"
    },
    {
      variable: "Ra224",
      equation: "Th228 * k2 - Ra224 * k3",
      initialValue: "0",
      allownegative: false,        
      uom: "%"      
    }, {
      variable: "Pb212",
      equation: "Ra224 * k3 - Pb212 * k4",
      initialValue: "0",
      allownegative: false,  
      uom: "%"           
    }, {
      variable: "Pb208",
      equation: "Pb212 * k4",
      initialValue: "0",
      allownegative: false,    
      uom: "%"          
    }
  ],
  constants: [
    {
      varName: "k1",
      varValue: 0.12,
      uom: "1/year"
    },
    {
      varName: "k2",
      varValue: 0.36,
      uom: "1/year"
    },
    {
      varName: "k3",
      varValue: 69,
      uom: "1/year"      
    },
    {
      varName: "k4",
      varValue: 573,
      uom: "1/year"      
    }        
  ],
  dependentVar: "t",
  uom: "years"
};


export const initialIntegrationParams = {
  start: 0,
  end: 50,
  stepsize: 0.003,
  algorithm: "RK4",
};