from fastapi import FastAPI
import psycopg
from psycopg.rows import dict_row

app = FastAPI()


conn = psycopg.connect("host=localhost port=5432 dbname=postgres user=postgres password=my_27_postGRES!")




@app.get("/ports")
def get_ports():
    port_list = []
    cursor = conn.cursor()

    cursor.execute("SELECT (id, safe, sus) FROM sus_table")
    for record in cursor:
        port_list.append({"id": record[0][0], "safe": record[0][1], "sus": record[0][2]})

    return port_list

@app.get("/ports/{port_name}")
def get_specific_port(port_name: str):
    ret = {}
    cursor = conn.cursor(row_factory=dict_row)

    cursor.execute("SELECT * FROM docking_table WHERE port=(%s) ORDER BY last_update DESC LIMIT 20;", [port_name])
    records = []
    for record in cursor:
        records.append(record)
    ret["records"] = records

    cursor.execute("SELECT * FROM sus_table WHERE id=(%s);", [port_name])
    ret["classification"] = cursor.fetchone()
    return ret

# todo when there is fetching old records/ships from the docking table to update previous ports
@app.get("/watchlist")
def unsafe_ships():
    ret = {}
    cursor = conn.cursor(row_factory=dict_row)

    cursor.execute("""
                   SELECT * FROM docking_table WHERE docking_table.ship_id IN 
                    (SELECT sub.ship_id FROM docking_table sub WHERE sub.suspicious = true AND 
                    sub.last_update > NOW() - INTERVAL '24 hours' GROUP BY sub.ship_id HAVING COUNT(*) > 1) 
                    ORDER BY docking_table.last_update DESC;
    """)

    for record in cursor:
        id = record["ship_id"]
        if (id not in ret):
            array = []
            ret[id] = array
        ret[id].append(record)
    return ret

@app.websocket("/live")
def get_live_ships():
    ret = []
    cursor = conn.cursor(row_factory=dict_row)

    cursor.execute("SELECT * from docking_table ORDER BY docking_table.last_update DESC LIMIT 20;")

    for record in cursor:
        ret.append(record)
    return ret