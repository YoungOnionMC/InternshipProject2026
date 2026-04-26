from fastapi import FastAPI
import psycopg
from psycopg.rows import dict_row

app = FastAPI()


conn = psycopg.connect("host=localhost port=5432 dbname=postgres user=postgres password=my_27_postGRES!")




@app.get("/ports")
def get_ports():
    port_list = {}
    cursor = conn.cursor()

    cursor.execute("SELECT (id, safe, sus) FROM sus_table")
    for record in cursor:
        port_list[record[0][0]] = [record[0][1], record[0][2]]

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
    pass

@app.get("/live")
def get_live_ships():
    pass