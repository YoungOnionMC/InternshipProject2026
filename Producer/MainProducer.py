import json
import random
import datetime
import time

import redis

import psycopg
from psycopg.rows import dict_row

galaxies = [
    "Milky Way",
    "Alpha Centauri",
    "Andromeda",
    "Pinwheel",
    "Tadpole",
    "Whirlpool",
    "Barnard's",
    "Triangulum"
]

cargo = [
    "water",
    "medicine",
    "minerals",
    "dark_matter",
    "spice",
    "ions",
    "inhabitants"
]

def generateShipID():
    alpha = "ABCDEFGHIJKLMNOPQRSTUVWXYZ"
    prefix = random.choice(alpha) + random.choice(alpha)
    prefix += '-' + str(int(random.randrange(0, 9999)))
    return prefix

def random_date(start: datetime, end: datetime):
    """
    This function will return a random datetime between two datetime 
    objects.
    """
    delta = end - start
    int_delta = (delta.days * 24 * 60 * 60) + delta.seconds
    random_second = random.randrange(int_delta)
    return start + datetime.timedelta(seconds=random_second)

def generateNewRecord():
    JSON = {}

    JSON["ship_id"] = generateShipID()

    if(random.random() > 0.001):
        JSON["port"] = random.choices(galaxies, weights = [0.17, 0.19, 0.05, 0.08, 0.19, 0.15, 0.03, 0.15])[0]

    if(random.random() > 0.03):
        
        itemList = []
        items = random.randint(1, 3)
        for i in range(items):
            x = random.choices(cargo, weights=[0.3, 0.25, 0.25, 0.01, 0.03, 0.08, 0.1])
            while(x in itemList):
                x = random.choice(cargo, weights=[0.3, 0.25, 0.25, 0.01, 0.03, 0.08, 0.1])
            itemList.append(x[0])
        JSON["cargo_manifest"] = itemList

    if(random.random() > 0.001):
        JSON["crew_count"] = random.randint(1, 50) 

    if(random.random() > 0.001):
        JSON["arrival_time"] = random_date(datetime.datetime(2100, 1, 1), datetime.datetime(2200, 12, 31)).isoformat()

    if(random.random() > 0.01):
        portList = []
        ports = random.randint(1, 3)
        for i in range(ports):
            x = random.choice(galaxies)
            while(x in portList):
                x = random.choice(galaxies)
            portList.append(x)
        JSON["prev_ports"] = portList
    return JSON

def editExistingRecord():
    pass

def send_to_redis(client: redis.Redis, json: str):
    # print(json)
    client.lpush("docking_request_queue", json)

def main():
    redis_client = redis.Redis(host='localhost', port=6379, db=0)
    conn = psycopg.connect("host=localhost port=5432 dbname=postgres user=postgres password=my_27_postGRES!")
    while(True):
        jsons_packet_size = random.randint(1, 20)
        ms_between_packet = random.randint(10, 6000)
        modified_jsons = 0
        new_jsons = 0
        for i in range(jsons_packet_size):
            if(random.random() > 1.6):
                JSON = json.dumps(editExistingRecord())
                modified_jsons += 1
            else:
                JSON = json.dumps(generateNewRecord())
                new_jsons += 1
            send_to_redis(redis_client, JSON)
        print(f"Added {jsons_packet_size} records, modified {modified_jsons} records")
        time.sleep(ms_between_packet / 1000)

main()