import { useEffect, useState, type Dispatch, type SetStateAction } from 'react'
import { PieChart, pieClasses } from '@mui/x-charts/PieChart';
import type { PieItemId, PieItemIdentifier } from '@mui/x-charts';

interface GeneralPortInfo {
  id: string;
  safe: number;
  sus: number;
}

interface PieChartProps {
  // ports: GeneralPortInfo[]
  setSelectedPortId: React.Dispatch<SetStateAction<string | null>>
}

export const PortsPieChart = ({setSelectedPortId}: PieChartProps ) => {
  const [ports, setPorts] = useState<GeneralPortInfo[]>([]);
  

  useEffect(() => {
    const controller = new AbortController();
    const fetchPorts = async () => {
      try {
        const response = await fetch('/api/ports', {signal: controller.signal});
        const result = response.json();
        setPorts(await result);
      } catch (err: any) {
          if(err.name !== 'AbortError') {
            console.error(err);
          }
      }
    };

    fetchPorts();

    const id = setInterval(fetchPorts, 5000);
    return () => {
      clearInterval(id);
      controller.abort();
    };
  }, []);
  const pieData = ports.map((port) => ({
    id: port.id,
    label: port.id,
    value: Number(port.safe) + Number(port.sus),
    safe: Number(port.safe)
  }));

  const pieSettings = [
    {
      id: 'galaxy-data',
      data: pieData,
      innerRadius: 30,
      startAngle: -135,
      endAngle: 135,
      paddingAngle: 1,
      cornerRadius: 3
    },
  ];

  const handleClick = (event: React.MouseEvent, value: PieItemIdentifier) => {
      const dataItem = pieData[value.dataIndex];
      setSelectedPortId(dataItem.id);
  }

  return (
    <div>
      <h2>General Port Statistics</h2>
      <PieChart
        series={pieSettings}
        width={200}
        height={200}
        
        onItemClick={handleClick}
      />
      
    </div>
  );
};