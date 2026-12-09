const jwt = require('jsonwebtoken');
const { db } = require('../models');

// Layer 1: Authentication - memverifikasi keberadaan dan validitas JWT
const authenticate = (req, res, next) => {
  const authHeader = req.headers.authorization;

  if (!authHeader || !authHeader.startsWith('Bearer ')) {
    return res.status(401).json({
      success: false,
      message: 'Akses ditolak, token tidak ada'
    });
  }

  const token = authHeader.split(' ')[1];
  if (!token) {
    return res.status(401).json({
      success: false,
      message: 'Akses ditolak, token tidak ada'
    });
  }

  try {
    const decoded = jwt.verify(token, process.env.JWT_SECRET);
    req.user = decoded;
    next();
  } catch (error) {
    return res.status(403).json({
      success: false,
      message: 'Token tidak valid atau kadaluarsa'
    });
  }
};

// Layer 2: Authorization - memastikan akun pengguna masih terdaftar dan berhak mengakses katalog
const authorize = async (req, res, next) => {
  try {
    if (!req.user || !req.user.id) {
      return res.status(403).json({
        success: false,
        message: 'Akses ditolak, akun tidak memiliki otorisasi'
      });
    }

    const account = await db.Account.findByPk(req.user.id, {
      attributes: ['id', 'username', 'email']
    });

    if (!account) {
      return res.status(403).json({
        success: false,
        message: 'Akses ditolak, akun tidak memiliki otorisasi'
      });
    }

    req.account = account;
    next();
  } catch (error) {
    next(error);
  }
};

const authMiddleware = [authenticate, authorize];

module.exports = {
  authenticate,
  authorize,
  authMiddleware
};
