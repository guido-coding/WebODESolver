import {useState} from 'react';
import {Header} from './Header.jsx';
import { Scatter } from "react-chartjs-2";

import { Chart as ChartJS,
  LinearScale,
  PointElement,
  LineElement,
  Tooltip,
  Legend, } from "chart.js";

ChartJS.register(LinearScale, PointElement, LineElement, Tooltip, Legend);

export function Graph({graphData}) {

  let rows = [];
  for (let graph in graphData) {
    rows.push(
      <div key={graph} className="graph" >
        <Scatter options={graphData[graph].options} data={graphData[graph]} />
      </div>
    );
  }

  const [visible, setVisible] = useState(true);

  if (rows.length === 0) {
    rows.push(
        <p key="emptyresult">
          No results to show.
        </p>
    );
  }
  return (
      <div className="box" id="graphpanel">
        <Header title="Results" visible={visible} setVisible={setVisible} displayClass="header" />
        {visible ? 
          <div className="content">
            <div className="graphContainer">
              {rows}
            </div>
          </div>
          : <></>
        }
      </div>
  );
}