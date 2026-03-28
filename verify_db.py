import sqlite3

db_path = r"c:\exam_ai1\instance\database.db"
conn = sqlite3.connect(db_path)
conn.row_factory = sqlite3.Row
cursor = conn.cursor()
cursor.execute("SELECT * FROM theory_results")
rows = cursor.fetchall()
print("Theory Results:")
for row in rows:
    print(dict(row))
