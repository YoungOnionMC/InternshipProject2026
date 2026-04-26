from fastapi import FastAPI

app = FastAPI()

print(app.version)



@app.get("/ports")
def get_ports():
    return {"Hello": "World"}

@app.get("/ports/{port_name}")
def get_specific_port(port_name: str):
    return { "port_name": port_name }

@app.get("/watchlist")
def unsafe_ships():
    pass

@app.get("/live")
def get_live_ships():
    pass