# /// script
# requires-python = ">=3.11"
# dependencies = [
#     "convex",
# ]
# ///

import os
import json

try:
    from convex import ConvexClient
except ImportError:
    ConvexClient = None

def generate_workout_data():
    db = {
        "exercises": [],
        "programs": [],
        "program_weeks": [],
        "workout_templates": [],
        "template_exercises": []
    }
    
    # ==========================================
    # 1. CORE DICTIONARY: EXERCISES
    # ==========================================
    exercises_raw = {
        "ex_dead_hang": {"name": "Dead hang", "main_body_part": "Spine", "equipment": "Bodyweight", "is_unilateral": False},
        "ex_scapular_pull_up": {"name": "Scapular pull-up", "main_body_part": "Back", "equipment": "Bodyweight", "is_unilateral": False},
        "ex_goblet_squat": {"name": "Goblet squat", "main_body_part": "Legs", "equipment": "Kettlebell", "is_unilateral": False},
        "ex_band_pull_apart": {"name": "Band pull-apart", "main_body_part": "Shoulders", "equipment": "Band", "is_unilateral": False},
        "ex_barbell_back_squat": {"name": "Barbell Back Squat", "main_body_part": "Legs", "equipment": "Barbell", "is_unilateral": False},
        "ex_barbell_bench_press": {"name": "Barbell Bench Press", "main_body_part": "Chest", "equipment": "Barbell", "is_unilateral": False},
        "ex_weighted_pull_up": {"name": "Weighted Pull-Up", "main_body_part": "Back", "equipment": "Bodyweight", "is_unilateral": False},
        "ex_barbell_hip_thrust": {"name": "Barbell Hip Thrust", "main_body_part": "Glutes", "equipment": "Barbell", "is_unilateral": False},
        "ex_cable_fly": {"name": "High Cable Fly / Incline Cable Fly", "main_body_part": "Chest", "equipment": "Cable", "is_unilateral": False},
        "ex_leg_press": {"name": "Leg Press", "main_body_part": "Legs", "equipment": "Machine", "is_unilateral": False},
        "ex_cable_lateral_raise": {"name": "Cable Lateral Raise", "main_body_part": "Shoulders", "equipment": "Cable", "is_unilateral": True},
        "ex_cable_face_pull": {"name": "Cable Face Pull", "main_body_part": "Shoulders", "equipment": "Cable", "is_unilateral": False},
        "ex_kb_swing": {"name": "KB Swing (Russian)", "main_body_part": "Glutes", "equipment": "Kettlebell", "is_unilateral": False},
        "ex_cat_cow": {"name": "Cat-cow + thoracic rotation", "main_body_part": "Spine", "equipment": "Bodyweight", "is_unilateral": False},
        "ex_90_90_stretch": {"name": "90/90 hip stretch", "main_body_part": "Hips", "equipment": "Bodyweight", "is_unilateral": False},
        "ex_rdl_bar": {"name": "Romanian deadlift (bar only)", "main_body_part": "Hamstrings", "equipment": "Barbell", "is_unilateral": False},
        "ex_band_w_raise": {"name": "Band pull-apart + W-raise", "main_body_part": "Shoulders", "equipment": "Band", "is_unilateral": False},
        "ex_deadlift": {"name": "Conventional Deadlift", "main_body_part": "Back", "equipment": "Barbell", "is_unilateral": False},
        "ex_ohp": {"name": "Barbell Overhead Press", "main_body_part": "Shoulders", "equipment": "Barbell", "is_unilateral": False},
        "ex_dip": {"name": "Weighted Parallel Bar Dip", "main_body_part": "Chest", "equipment": "Bodyweight", "is_unilateral": False},
        "ex_hamstring_curl": {"name": "Lying Hamstring Curl", "main_body_part": "Hamstrings", "equipment": "Machine", "is_unilateral": False},
        "ex_shrug": {"name": "Barbell Shrug", "main_body_part": "Back", "equipment": "Barbell", "is_unilateral": False},
        "ex_incline_curl": {"name": "Cable Incline Curl (EZ bar or straight)", "main_body_part": "Arms", "equipment": "Cable", "is_unilateral": False},
        "ex_tricep_pushdown": {"name": "Cable Tricep Pushdown (rope)", "main_body_part": "Arms", "equipment": "Cable", "is_unilateral": False},
        "ex_calf_raise": {"name": "Single-leg Standing Calf Raise (step)", "main_body_part": "Calves", "equipment": "Bodyweight", "is_unilateral": True},
        "ex_hanging_leg_raise": {"name": "Hanging Leg Raise (progress to L-sit)", "main_body_part": "Core", "equipment": "Bodyweight", "is_unilateral": False},
        "ex_wall_slides": {"name": "Wall slides", "main_body_part": "Shoulders", "equipment": "Bodyweight", "is_unilateral": False},
        "ex_deep_squat": {"name": "Deep squat hold (BW)", "main_body_part": "Legs", "equipment": "Bodyweight", "is_unilateral": False},
        "ex_pike_push_up": {"name": "Pike push-up", "main_body_part": "Shoulders", "equipment": "Bodyweight", "is_unilateral": False},
        "ex_pendlay_row": {"name": "Barbell Pendlay Row", "main_body_part": "Back", "equipment": "Barbell", "is_unilateral": False},
        "ex_squat_variation": {"name": "Front Squat or Paused Back Squat", "main_body_part": "Legs", "equipment": "Barbell", "is_unilateral": False},
        "ex_archer_push_up": {"name": "Archer Push-Up → Ring Push-Up", "main_body_part": "Chest", "equipment": "Bodyweight", "is_unilateral": True},
        "ex_leg_extension": {"name": "Leg Extension", "main_body_part": "Legs", "equipment": "Machine", "is_unilateral": False},
        "ex_rear_delt_fly": {"name": "DB or Cable Rear Delt Fly", "main_body_part": "Shoulders", "equipment": "Cable/Dumbbell", "is_unilateral": False},
        "ex_ez_curl": {"name": "EZ Bar Curl", "main_body_part": "Arms", "equipment": "Barbell", "is_unilateral": False},
        "ex_oh_tricep_ext": {"name": "Cable Overhead Tricep Extension (rope)", "main_body_part": "Arms", "equipment": "Cable", "is_unilateral": False},
        "ex_copenhagen": {"name": "Copenhagen Plank", "main_body_part": "Legs", "equipment": "Bodyweight", "is_unilateral": True},
        "ex_ab_wheel": {"name": "Ab Wheel Rollout", "main_body_part": "Core", "equipment": "Bodyweight", "is_unilateral": False},
    }
    
    for k, v in exercises_raw.items():
        v["id"] = k # Mock ID for reference building
        db["exercises"].append(v)
        
    # ==========================================
    # 2. PROGRAM
    # ==========================================
    program_id = "prog_1"
    db["programs"].append({
        "id": program_id,
        "name": "YOUR TRAINING PLAN: Push/Pull/Legs Full Body",
        "description": "Custom Programme · Advanced · Full Commercial Gym · v3\nHypertrophy + Health + Function. Mon · Wed · Fri · 21 weeks. Based on SBS-adapted and GZCL-tiered logic."
    })
    
    # ==========================================
    # 3. PROGRAM WEEKS & WORKOUT TEMPLATES
    # ==========================================
    intensity_rows = [
        {"week": 1, "block": "Volume", "sets_reps": "3x10", "percent": "65%", "amrap": True, "t2_note": "Bodyweight, controlled", "is_deload": False},
        {"week": 2, "block": "Volume", "sets_reps": "3x10", "percent": "70%", "amrap": True, "t2_note": "Bodyweight, push reps", "is_deload": False},
        {"week": 3, "block": "Volume", "sets_reps": "3x8", "percent": "72.5%", "amrap": True, "t2_note": "Bodyweight, push reps", "is_deload": False},
        {"week": 4, "block": "Volume", "sets_reps": "4x8", "percent": "70%", "amrap": True, "t2_note": "Add small weight if 3×8 hit", "is_deload": False},
        {"week": 5, "block": "Volume", "sets_reps": "4x8", "percent": "72.5%", "amrap": True, "t2_note": "Weighted", "is_deload": False},
        {"week": 6, "block": "Volume", "sets_reps": "4x6", "percent": "75%", "amrap": True, "t2_note": "Weighted, progress load", "is_deload": False},
        {"week": 7, "block": "Deload", "sets_reps": "3x5", "percent": "55%", "amrap": False, "t2_note": "Bodyweight only — quality", "is_deload": True},
        {"week": 8, "block": "Strength", "sets_reps": "4x6", "percent": "75%", "amrap": True, "t2_note": "Weighted", "is_deload": False},
        {"week": 9, "block": "Strength", "sets_reps": "4x6", "percent": "77.5%", "amrap": True, "t2_note": "Weighted", "is_deload": False},
        {"week": 10, "block": "Strength", "sets_reps": "4x5", "percent": "80%", "amrap": True, "t2_note": "Heavier weighted", "is_deload": False},
        {"week": 11, "block": "Strength", "sets_reps": "4x5", "percent": "80%", "amrap": True, "t2_note": "Heavier weighted", "is_deload": False},
        {"week": 12, "block": "Strength", "sets_reps": "4x4", "percent": "82.5%", "amrap": True, "t2_note": "Near max weight", "is_deload": False},
        {"week": 13, "block": "Strength", "sets_reps": "5x4", "percent": "82.5%", "amrap": True, "t2_note": "Near max weight", "is_deload": False},
        {"week": 14, "block": "Deload", "sets_reps": "3x5", "percent": "55%", "amrap": False, "t2_note": "Bodyweight — quality", "is_deload": True},
        {"week": 15, "block": "Peak", "sets_reps": "4x4", "percent": "82.5%", "amrap": True, "t2_note": "Max weight", "is_deload": False},
        {"week": 16, "block": "Peak", "sets_reps": "4x3", "percent": "85%", "amrap": True, "t2_note": "Max weight", "is_deload": False},
        {"week": 17, "block": "Peak", "sets_reps": "4x3", "percent": "85%", "amrap": True, "t2_note": "Max weight", "is_deload": False},
        {"week": 18, "block": "Peak", "sets_reps": "5x3", "percent": "85%", "amrap": True, "t2_note": "Max weight", "is_deload": False},
        {"week": 19, "block": "Peak", "sets_reps": "4x2", "percent": "87.5%", "amrap": True, "t2_note": "Max weight", "is_deload": False},
        {"week": 20, "block": "Peak", "sets_reps": "5x2", "percent": "87.5%", "amrap": True, "t2_note": "Max weight", "is_deload": False},
        {"week": 21, "block": "Deload + Test", "sets_reps": "3x5", "percent": "55%", "amrap": False, "t2_note": "Bodyweight — reflect", "is_deload": True},
    ]

    day_a_base = [
        {"ex_id": "ex_dead_hang", "sets": 2, "duration": 30, "notes": "30 sec — decompress spine"},
        {"ex_id": "ex_scapular_pull_up", "sets": 2, "min_reps": 8, "max_reps": 8, "notes": "Activate lats"},
        {"ex_id": "ex_goblet_squat", "sets": 2, "min_reps": 10, "max_reps": 10, "notes": "Light KB, deep"},
        {"ex_id": "ex_band_pull_apart", "sets": 2, "min_reps": 15, "max_reps": 15, "notes": "Shoulder capsule prep"},
        {"ex_id": "ex_barbell_back_squat", "is_t1": True, "group_id": "superset_t1", "notes": "Brace hard, break at hips/knees"},
        {"ex_id": "ex_weighted_pull_up", "is_t2": True, "sets": 3, "min_reps": 5, "max_reps": 8, "group_id": "superset_t1", "notes": "Dead hang start. Superset in squat rest."},
        {"ex_id": "ex_barbell_bench_press", "is_t1": True, "notes": "Controlled descent, leg drive"},
        {"ex_id": "ex_barbell_hip_thrust", "is_t3": True, "sets": 3, "min_reps": 10, "max_reps": 12, "notes": "Full hip extension"},
        {"ex_id": "ex_cable_fly", "is_t3": True, "sets": 3, "min_reps": 12, "max_reps": 15, "notes": "Constant tension arc"},
        {"ex_id": "ex_leg_press", "is_t3": True, "sets": 3, "min_reps": 10, "max_reps": 15, "notes": "Supplemental quad volume"},
        {"ex_id": "ex_cable_lateral_raise", "is_t3": True, "sets": 3, "min_reps": 12, "max_reps": 15, "notes": "Tension at bottom of range"},
        {"ex_id": "ex_cable_face_pull", "is_t3": True, "sets": 2, "min_reps": 15, "max_reps": 20, "notes": "External rotation emphasis"},
        {"ex_id": "ex_kb_swing", "is_t3": True, "sets": 3, "min_reps": 15, "max_reps": 15, "notes": "Optional finisher"}
    ]

    day_b_base = [
        {"ex_id": "ex_cat_cow", "sets": 1, "min_reps": 20, "max_reps": 20, "notes": "10 cat-cows + 10 rotations each side"},
        {"ex_id": "ex_90_90_stretch", "sets": 1, "duration": 120, "notes": "60 sec/side"},
        {"ex_id": "ex_rdl_bar", "sets": 2, "min_reps": 10, "max_reps": 10, "notes": "Groove hinge pattern"},
        {"ex_id": "ex_band_w_raise", "sets": 2, "min_reps": 22, "max_reps": 22, "notes": "12 pull-aparts into 10 W-raises"},
        {"ex_id": "ex_deadlift", "is_t1": True, "group_id": "superset_t1", "notes": "Reset every rep. Hinge."},
        {"ex_id": "ex_dip", "is_t2": True, "sets": 3, "min_reps": 6, "max_reps": 10, "group_id": "superset_t1", "notes": "Upper arm parallel. Superset in DL rest."},
        {"ex_id": "ex_ohp", "is_t1": True, "notes": "Brace hard"},
        {"ex_id": "ex_hamstring_curl", "is_t3": True, "sets": 3, "min_reps": 10, "max_reps": 12, "notes": "Slow 3-sec eccentric"},
        {"ex_id": "ex_shrug", "is_t3": True, "sets": 3, "min_reps": 10, "max_reps": 12, "notes": "Straight up, 1-sec hold"},
        {"ex_id": "ex_incline_curl", "is_t3": True, "sets": 3, "min_reps": 10, "max_reps": 12, "notes": "Stretch at bottom"},
        {"ex_id": "ex_tricep_pushdown", "is_t3": True, "sets": 3, "min_reps": 12, "max_reps": 15, "notes": "Flare rope at bottom"},
        {"ex_id": "ex_calf_raise", "is_t3": True, "sets": 3, "min_reps": 15, "max_reps": 20, "notes": "Slow eccentric"},
        {"ex_id": "ex_hanging_leg_raise", "is_t3": True, "sets": 3, "min_reps": 10, "max_reps": 15, "notes": "Progress to L-sit"}
    ]

    day_c_base = [
        {"ex_id": "ex_wall_slides", "sets": 2, "min_reps": 10, "max_reps": 10, "notes": "Thoracic extension"},
        {"ex_id": "ex_deep_squat", "sets": 2, "duration": 30, "notes": "Ankle/hip mobility"},
        {"ex_id": "ex_pike_push_up", "sets": 2, "min_reps": 8, "max_reps": 8, "notes": "Shoulder warmup"},
        {"ex_id": "ex_band_pull_apart", "sets": 2, "min_reps": 15, "max_reps": 15, "notes": "Rear delt activation"},
        {"ex_id": "ex_pendlay_row", "is_t1": True, "group_id": "superset_t1", "notes": "Bar returns to floor each rep"},
        {"ex_id": "ex_archer_push_up", "is_t2": True, "sets": 3, "min_reps": 6, "max_reps": 10, "group_id": "superset_t1", "notes": "Archer/Ring push-up. Superset in row rest."},
        {"ex_id": "ex_squat_variation", "is_t1": True, "notes": "Front Squat or Paused Back Squat"},
        {"ex_id": "ex_leg_extension", "is_t3": True, "sets": 3, "min_reps": 12, "max_reps": 15, "notes": "Terminal knee extension"},
        {"ex_id": "ex_rear_delt_fly", "is_t3": True, "sets": 3, "min_reps": 12, "max_reps": 15, "notes": "Lead with elbows"},
        {"ex_id": "ex_ez_curl", "is_t3": True, "sets": 3, "min_reps": 8, "max_reps": 10, "notes": "2-sec eccentric"},
        {"ex_id": "ex_oh_tricep_ext", "is_t3": True, "sets": 3, "min_reps": 12, "max_reps": 15, "notes": "Long head stretch"},
        {"ex_id": "ex_copenhagen", "is_t3": True, "sets": 2, "duration": 40, "notes": "20-30s per side"},
        {"ex_id": "ex_ab_wheel", "is_t3": True, "sets": 3, "min_reps": 8, "max_reps": 10, "notes": "From knees first. Anti-extension."}
    ]

    def process_day(template_id, base_exercises, intensity_info):
        t_exercises = []
        is_deload = intensity_info["is_deload"]
        
        # Parse T1 sets/reps
        t1_parts = intensity_info["sets_reps"].split("x")
        t1_sets = int(t1_parts[0])
        t1_reps = int(t1_parts[1])
        
        for idx, base_ex in enumerate(base_exercises):
            ex = base_ex.copy()
            ex["id"] = f"{template_id}_tex_{idx+1}"
            ex["workout_template_id"] = template_id
            ex["exercise_id"] = ex.pop("ex_id")
            ex["order"] = idx + 1
            
            # Fill missing defaults according to schema
            if "min_weight" not in ex: ex["min_weight"] = None
            if "max_weight" not in ex: ex["max_weight"] = None
            if "min_reps" not in ex: ex["min_reps"] = None
            if "max_reps" not in ex: ex["max_reps"] = None
            if "duration" not in ex: ex["duration"] = None
            if "distance" not in ex: ex["distance"] = None
            if "group_id" not in ex: ex["group_id"] = None

            is_t1 = ex.pop("is_t1", False)
            is_t2 = ex.pop("is_t2", False)
            is_t3 = ex.pop("is_t3", False)
            
            if is_t1:
                ex["sets"] = t1_sets if not is_deload else 3
                ex["min_reps"] = t1_reps if not is_deload else 5
                ex["max_reps"] = -1 if intensity_info["amrap"] and not is_deload else 5
                ex["notes"] = f"{ex['notes']} | Intensity: {intensity_info['percent']}"
            
            if is_t2:
                ex["notes"] = f"{ex['notes']} | Progression: {intensity_info['t2_note']}"
            
            if is_t3 and is_deload:
                # Deload rule: drop 1 set for T3
                if ex["sets"] and ex["sets"] > 1:
                    ex["sets"] -= 1

            t_exercises.append(ex)
        return t_exercises

    for week_info in intensity_rows:
        week_number = week_info["week"]
        pw_id = f"pw_{week_number}"
        
        db["program_weeks"].append({
            "id": pw_id,
            "program_id": program_id,
            "week_number": week_number,
            "notes": f"Block: {week_info['block']} | T1 Intensity: {week_info['percent']}"
        })
        
        # Monday (Day 1)
        tm_mon_id = f"wt_{week_number}_1"
        db["workout_templates"].append({
            "id": tm_mon_id,
            "program_week_id": pw_id,
            "day_of_week": 1,
            "name": "Day A — Squat · Horizontal Push · Glute Drive",
            "notes": "Quad · Upper pec · Glute max · Lateral delt · Lats · Core"
        })
        db["template_exercises"].extend(process_day(tm_mon_id, day_a_base, week_info))
        
        # Wednesday (Day 3)
        tm_wed_id = f"wt_{week_number}_3"
        db["workout_templates"].append({
            "id": tm_wed_id,
            "program_week_id": pw_id,
            "day_of_week": 3,
            "name": "Day B — Hinge · Vertical Push · Hamstring · Trap",
            "notes": "Posterior chain · Overhead strength · Hamstring isolation · Upper trap · Calf · Dip skill"
        })
        db["template_exercises"].extend(process_day(tm_wed_id, day_b_base, week_info))
        
        # Friday (Day 5)
        tm_fri_id = f"wt_{week_number}_5"
        db["workout_templates"].append({
            "id": tm_fri_id,
            "program_week_id": pw_id,
            "day_of_week": 5,
            "name": "Day C — Row · Squat Variation · Rear Delt · Quad Iso",
            "notes": "Horizontal pull · Upper back density · Quad isolation · Rear delt · Archer push-up skill"
        })
        db["template_exercises"].extend(process_day(tm_fri_id, day_c_base, week_info))

    return db

def seed_to_convex(db, convex_url):
    if not ConvexClient:
        print("Warning: convex python module not installed. Skipping live insert.")
        return

    client = ConvexClient(convex_url)
    print(f"Connecting to Convex at {convex_url}...")
    
    # Run the seed mutation in a single transaction
    client.mutation("seed:run", {"db": db})
    
    print("Database successfully seeded!")

if __name__ == "__main__":
    db = generate_workout_data()
    
    # Save a JSON backup
    with open("workout_seed.json", "w") as f:
        json.dump(db, f, indent=2)
        
    print("Generated complete schema structure.")
    print(f"Found {len(db['exercises'])} unique exercises.")
    print(f"Generated {len(db['program_weeks'])} program weeks.")
    print(f"Generated {len(db['workout_templates'])} workout templates.")
    print(f"Generated {len(db['template_exercises'])} template exercises mapping to schema.")
    print("Data saved to 'workout_seed.json'")
    
    seed_to_convex(db, "https://rightful-perch-511.eu-west-1.convex.cloud")
