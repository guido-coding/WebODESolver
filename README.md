# Web ODE Solver
Integrate models based on systems of differential equations (ODEs), fit model parameters based on (experimental) datasets, and perform sensitivity analyses of the model.

## Key features
* Import data that is plotted alongside the model graphs.
* Solve (integrate) systems of differential equations. Equations can be typed as text. Add/remove equations as needed.
* Define model constants and variables.
* Plot results.
* Fit parameters within systems of differential equations based on imported data.
* Perform sensitivity analysis on model inputs.

## Project setup
Front end:  
* React using VITE framework  
* Using Chart.js for plotting graphs  

Back end:  
* Maven project using Spring Boot Framework (Java)
* Uses [Equation parser project](https://github.com/guido-coding/equationparser) to calculate results from entered equation. Install .jar files located in the lib directory in the local Maven respository and update pom.xml file.

## Example
<img width="378" height="1171" alt="webodesolverfull" src="https://github.com/user-attachments/assets/64065197-0897-4752-a6a2-9f8e59fac3fe" />

