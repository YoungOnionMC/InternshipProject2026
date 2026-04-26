from fastapi import FastAPI
import psycopg
from psycopg.rows import dict_row

app = FastAPI()


conn = psycopg.connect("host=localhost port=5432 dbname=postgres user=postgres password=my_27_postGRES!")




@app.get("/ports")
def get_ports():
    port_list = {}
    cursor = conn.cursor()

    cursor.execute("SELECT * FROM docking_table")

    return {"Hello": "World"}

@app.get("/ports/{port_name}")
def get_specific_port(port_name: str):
    port_list = {}
    cursor = conn.cursor(row_factory=dict_row)

    cursor.execute("SELECT * FROM docking_table WHERE port=(%s) ORDER BY last_update DESC LIMIT 3;", [port_name])
    for record in cursor:
        print(record["crew_count"])

    cursor.execute("SELECT * FROM sus_table WHERE id=(%s);", [port_name])
    for record in cursor:
        print(record)
    #print("Safe count: " + cursor.fetchone()["safe"])
    return { "port_name": port_name }

@app.get("/watchlist")
def unsafe_ships():
    pass

@app.get("/live")
def get_live_ships():
    pass