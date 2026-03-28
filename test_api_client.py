import sys
sys.path.append(r"c:\exam_ai1")

from app import app
from flask_jwt_extended import create_access_token
import json

with app.app_context():
    # create a mock token for faculty (id=1 or 2)
    access_token = create_access_token(identity="1")
    
    with app.test_client() as client:
        response = client.get('/faculty/theory_results/22', headers={"Authorization": f"Bearer {access_token}"})
        print("Status:", response.status_code)
        if response.status_code == 200:
            print(json.dumps(response.get_json(), indent=2))
        else:
            print("Error:", response.get_data(as_text=True))
