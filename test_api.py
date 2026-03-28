import sys
import os
sys.path.append(r"c:\exam_ai1")

from app import app
from extensions import db
from models import TheoryResult

with app.app_context():
    r = TheoryResult.query.get(26)
    print("Direct object query:")
    print("ID:", r.id, "ExamID:", r.exam_id, "Score:", r.total_score, "FullName:", getattr(r, 'full_name', 'None'))
    
    results = TheoryResult.query.filter_by(exam_id=22).all()
    print("Exam 22 results:")
    for res in results:
        print("Item:", res.id, res.exam_id, res.student_roll, res.total_score, getattr(res, 'full_name', 'None'))
