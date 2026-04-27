import { useEffect, useState } from "react";
import { DataGrid, type GridColDef } from '@mui/x-data-grid';

interface SpecificPortInfoProps {
  portID: string | null;
}

interface ShipRecord {
    id: string;
    ship_id: string;
    port: string;
    cargo_manifest: string[];
    crew_count: number;
    arrival_time: Date;
    prev_ports: string[];
    suspicious: boolean;
}

interface Classification {
    id: string;
    safe: number;
    sus: number;
    last_update: Date;
}

interface SpecificPortInfo {
    records: ShipRecord[]
    classification: Classification;
}

export const SpecificPortInfo = ({portID}: SpecificPortInfoProps) => {

    const [portInfo, setPortInfo] = useState<SpecificPortInfo>();
    useEffect(() => {
        const controller = new AbortController();
        const fetchSpecificPort = async () => {
            if (portID !== null) {
                try {
                    const response = await fetch(`/api/ports/${portID}`, {signal: controller.signal});
                    const result = response.json();
                    setPortInfo(await result);
                } catch (err: any) {
                    if(err.name !== 'AbortError') {
                        console.error(err);
                    }
                }
            }
        };
    
        fetchSpecificPort();
        
        const id = setInterval(fetchSpecificPort, 5000);
        return () => {
          clearInterval(id);
          controller.abort();
        };
    }, [portID]);
    
    if (portID === null || !portInfo) {
      return (undefined);
    }

    const shipData = portInfo.records.map((ship) => ({
        id: ship.ship_id,
        crew_count: ship.crew_count,
        safe: !ship.suspicious,
        cargo: ship.cargo_manifest,
        arrival_time: new Date(ship.arrival_time)
    }));

    const columns: GridColDef[] = [
      { field: "id", headerName: "Ship ID", width: 90 },
      { field: "crew_count", headerName: "Crew Count", width: 100 },
      { field: "safe", headerName: "Safe", width: 80, type: "boolean" },
      { field: "cargo", headerName: "Cargo", width: 300 },
      { field: "arrival_time", headerName: "Arrival", width: 300, type:"dateTime"},
    ];

    return (
      <div style={{ maxWidth: '800px', maxHeight: '600px', overflow: 'auto' }}>
        <h5>Ship IDs at {portID}</h5>
        <DataGrid rows={shipData} columns={columns} />
      </div>
    );
};