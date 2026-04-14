const express = require("express");
const router = express.Router();

const studentController = require("../controllers/student.controller");
const { authenticate } = require("../middleware/auth.middleware");
const { authorizeRoles } = require("../middleware/role.middleware");
const { updateStudentSchema } = require("../validators/student.validator");
const { validate } = require("../middleware/validate.middleware");

router.get(
  "/me",
  authenticate,
  authorizeRoles("STUDENT"),
  studentController.getProfile,
);

// GET /api/v1/students/me/applications - Get all applications for logged-in student
router.get('/me/applications', authenticate, authorizeRoles('STUDENT'), async (req, res) => {
    try {
        const studentId = req.user.id;
        
        const query = `
            SELECT 
                a.id,
                a.status,
                a.applied_at,
                d.id as drive_id,
                d.title as drive_title,
                d.min_cgpa,
                d.deadline,
                c.name as company_name
            FROM applications a
            JOIN drives d ON a.drive_id = d.id
            JOIN companies c ON d.company_id = c.id
            WHERE a.student_id = ?
            ORDER BY a.applied_at DESC
        `;
        
        const applications = await db.query(query, [studentId]);
        res.json(applications);
    } catch (error) {
        res.status(500).json({ message: error.message });
    }
});

// GET /api/v1/offers/students/me - Already exists but verify
router.get('/offers/students/me', authenticate, authorizeRoles('STUDENT'), async (req, res) => {
    try {
        const userId = req.user.id;
        
        const studentQuery = `SELECT id FROM students WHERE user_id = ?`;
        const studentResult = await db.query(studentQuery, [userId]);
        
        if (studentResult.length === 0) {
            return res.status(404).json({ message: "Student profile not found" });
        }
        
        const studentId = studentResult[0].id;
        
        const query = `
            SELECT 
                o.id,
                o.package,
                o.status,
                o.created_at,
                d.title,
                c.name as company_name
            FROM offers o
            JOIN drives d ON o.drive_id = d.id
            JOIN companies c ON d.company_id = c.id
            WHERE o.student_id = ?
            ORDER BY o.created_at DESC
        `;
        
        const offers = await db.query(query, [studentId]);
        res.json(offers);
        
    } catch (error) {
        console.error('Error fetching student offers:', error);
        res.status(500).json({ message: "Server error: " + error.message });
    }
});


router.put(
  "/me",
  authenticate,
  authorizeRoles("STUDENT"),
  validate(updateStudentSchema),
  studentController.updateProfile,
);

module.exports = router;
