const express = require('express');
const cors = require('cors');
const bcrypt = require('bcryptjs');
require('dotenv').config();

const app = express();
const PORT = process.env.PORT || 3000;

// Middleware
app.use(cors());
app.use(express.json());

// Simple in-memory storage (không cần database)
const users = new Map();

// Không dùng MongoDB - chỉ dùng in-memory

// ========== USER APIs ==========
// Register user
app.post('/api/users/register', async (req, res) => {
  try {
    const { fullName, phone, email, password } = req.body;
    
    if (users.has(email)) {
      return res.status(400).json({ error: 'Người dùng đã tồn tại' });
    }

    const hashedPassword = await bcrypt.hash(password, 10);
    const userId = Date.now().toString();

    const user = {
      _id: userId,
      fullName,
      phone,
      email,
      password: hashedPassword,
      createdAt: new Date()
    };

    users.set(email, user);
    res.status(201).json({ 
      message: 'Đăng ký người dùng thành công',
      userId: userId
    });
  } catch (error) {
    res.status(500).json({ error: error.message });
  }
});

// Login user
app.post('/api/users/login', async (req, res) => {
  try {
    const { email, password } = req.body;
    
    const user = users.get(email);
    
    if (!user) {
      return res.status(401).json({ error: 'Thông tin đăng nhập không hợp lệ' });
    }

    const isPasswordValid = await bcrypt.compare(password, user.password);
    if (!isPasswordValid) {
      return res.status(401).json({ error: 'Thông tin đăng nhập không hợp lệ' });
    }

    res.json({ 
      message: 'Đăng nhập thành công',
      user: {
        id: user._id,
        fullName: user.fullName,
        email: user.email,
        phone: user.phone
      }
    });
  } catch (error) {
    res.status(500).json({ error: error.message });
  }
});

// Get user by ID
app.get('/api/users/:id', async (req, res) => {
  try {
    const user = await db.collection(COLLECTIONS.USERS).findOne({ 
      _id: new ObjectId(req.params.id) 
    });
    
    if (!user) {
      return res.status(404).json({ error: 'Không tìm thấy người dùng' });
    }

    res.json({
      id: user._id,
      fullName: user.fullName,
      email: user.email,
      phone: user.phone
    });
  } catch (error) {
    res.status(500).json({ error: error.message });
  }
});

// ========== EXPENSE APIs ==========
// Create expense
app.post('/api/expenses', async (req, res) => {
  try {
    const expense = {
      ...req.body,
      userId: new ObjectId(req.body.userId),
      createdAt: new Date()
    };
    
    const result = await db.collection(COLLECTIONS.EXPENSES).insertOne(expense);
    res.status(201).json({ 
      message: 'Tạo chi tiêu thành công',
      expenseId: result.insertedId 
    });
  } catch (error) {
    res.status(500).json({ error: error.message });
  }
});

// Get expenses by user ID
app.get('/api/expenses/user/:userId', async (req, res) => {
  try {
    const expenses = await db.collection(COLLECTIONS.EXPENSES)
      .find({ userId: new ObjectId(req.params.userId) })
      .sort({ createdAt: -1 })
      .toArray();
    
    res.json(expenses);
  } catch (error) {
    res.status(500).json({ error: error.message });
  }
});

// Update expense
app.put('/api/expenses/:id', async (req, res) => {
  try {
    const expenseId = req.params.id;
    const userId = req.body.userId; // userId từ request body
    
    // Kiểm tra expense có tồn tại và thuộc về user này không
    const expense = await db.collection(COLLECTIONS.EXPENSES).findOne({
      _id: new ObjectId(expenseId)
    });
    
    if (!expense) {
      return res.status(404).json({ error: 'Không tìm thấy chi tiêu' });
    }
    
    // Kiểm tra user có quyền sửa expense này không
    if (expense.userId.toString() !== userId) {
      return res.status(403).json({ error: 'Bạn không có quyền cập nhật chi tiêu này' });
    }
    
    const result = await db.collection(COLLECTIONS.EXPENSES).updateOne(
      { _id: new ObjectId(expenseId), userId: new ObjectId(userId) }, // Đảm bảo chỉ update expense của user này
      { $set: { ...req.body, updatedAt: new Date() } }
    );
    
    if (result.matchedCount === 0) {
      return res.status(404).json({ error: 'Không tìm thấy chi tiêu' });
    }

    res.json({ message: 'Cập nhật chi tiêu thành công' });
  } catch (error) {
    res.status(500).json({ error: error.message });
  }
});

// Delete expense
app.delete('/api/expenses/:id', async (req, res) => {
  try {
    const expenseId = req.params.id;
    const userId = req.query.userId; // userId từ query parameter
    
    // Kiểm tra expense có tồn tại và thuộc về user này không
    const expense = await db.collection(COLLECTIONS.EXPENSES).findOne({
      _id: new ObjectId(expenseId)
    });
    
    if (!expense) {
      return res.status(404).json({ error: 'Không tìm thấy chi tiêu' });
    }
    
    // Kiểm tra user có quyền xóa expense này không
    if (expense.userId.toString() !== userId) {
      return res.status(403).json({ error: 'Bạn không có quyền xóa chi tiêu này' });
    }
    
    const result = await db.collection(COLLECTIONS.EXPENSES).deleteOne({
      _id: new ObjectId(expenseId),
      userId: new ObjectId(userId) // Đảm bảo chỉ xóa expense của user này
    });
    
    if (result.deletedCount === 0) {
      return res.status(404).json({ error: 'Không tìm thấy chi tiêu' });
    }

    res.json({ message: 'Xóa chi tiêu thành công' });
  } catch (error) {
    res.status(500).json({ error: error.message });
  }
});

// ========== CATEGORY APIs ==========
// Get all categories by user ID
app.get('/api/categories/user/:userId', async (req, res) => {
  try {
    const categories = await db.collection(COLLECTIONS.CATEGORIES)
      .find({ userId: new ObjectId(req.params.userId) })
      .toArray();
    res.json(categories);
  } catch (error) {
    res.status(500).json({ error: error.message });
  }
});

// Create category
app.post('/api/categories', async (req, res) => {
  try {
    const category = {
      ...req.body,
      userId: new ObjectId(req.body.userId), // Thêm userId
      createdAt: new Date()
    };
    
    const result = await db.collection(COLLECTIONS.CATEGORIES).insertOne(category);
    res.status(201).json({ 
      message: 'Tạo danh mục thành công',
      categoryId: result.insertedId 
    });
  } catch (error) {
    res.status(500).json({ error: error.message });
  }
});

// Kiểm tra trạng thái server
app.get('/api/health', (req, res) => {
  res.json({ status: 'OK', message: 'Máy chủ đang chạy' });
});

// Khởi động server
app.listen(PORT, () => {
  console.log(`🚀 Máy chủ đang chạy tại http://localhost:${PORT}`);
  console.log("💾 In-memory storage đã sẵn sàng");
});

// Tắt server một cách an toàn
process.on('SIGINT', () => {
  console.log('Đang tắt server...');
  process.exit(0);
});

