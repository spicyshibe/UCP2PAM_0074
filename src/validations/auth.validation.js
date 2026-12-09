const { body } = require('express-validator');

exports.register = [
  body('username')
    .trim()
    .notEmpty().withMessage('Username wajib diisi')
    .isLength({ min: 3 }).withMessage('Username minimal 3 karakter')
    .custom((value) => {
      if (/\s/.test(value)) {
        throw new Error('Username tidak boleh mengandung spasi');
      }
      return true;
    }),
  body('email')
    .trim()
    .notEmpty().withMessage('Email wajib diisi')
    .isEmail().withMessage('Format email salah')
    .toLowerCase(),
  body('password')
    .notEmpty().withMessage('Password wajib diisi')
    .isLength({ min: 8 }).withMessage('Password minimal 8 karakter')
];

exports.login = [
  body('email')
    .trim()
    .notEmpty().withMessage('Email wajib diisi')
    .isEmail().withMessage('Format email salah')
    .toLowerCase(),
  body('password')
    .notEmpty().withMessage('Password wajib diisi')
];
