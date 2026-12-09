const AppError = require('../utils/appError');

const notFoundHandler = (req, res) => {
  res.status(404).json({
    success: false,
    message: 'Endpoint tidak ditemukan'
  });
};

// eslint-disable-next-line no-unused-vars
const errorHandler = (err, req, res, next) => {
  if (err instanceof SyntaxError && err.status === 400 && 'body' in err) {
    return res.status(400).json({
      success: false,
      message: 'Format JSON tidak valid'
    });
  }

  if (err instanceof AppError) {
    const response = {
      success: false,
      message: err.message
    };
    if (err.errors) {
      response.errors = err.errors;
    }
    return res.status(err.statusCode).json(response);
  }

  if (err.name === 'SequelizeUniqueConstraintError') {
    return res.status(409).json({
      success: false,
      message: err.errors?.[0]?.message || 'Data sudah digunakan'
    });
  }

  if (err.name === 'SequelizeValidationError' || err.name === 'SequelizeDatabaseError') {
    return res.status(400).json({
      success: false,
      message: err.errors?.[0]?.message || 'Data input tidak valid'
    });
  }

  if (err.name === 'JsonWebTokenError' || err.name === 'TokenExpiredError') {
    return res.status(403).json({
      success: false,
      message: 'Token tidak valid atau kadaluarsa'
    });
  }

  console.error('Unhandled error:', err);
  return res.status(500).json({
    success: false,
    message: 'Terjadi kesalahan pada server'
  });
};

module.exports = {
  notFoundHandler,
  errorHandler
};
