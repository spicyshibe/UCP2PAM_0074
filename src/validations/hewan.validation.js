const { body, param } = require('express-validator');

exports.idParam = [
  param('id')
    .isInt({ min: 1 }).withMessage('ID hewan harus berupa angka bulat positif')
];

const hewanBodyRules = [
  body('nama')
    .trim()
    .notEmpty().withMessage('Nama hewan wajib diisi'),
  body('jenis')
    .trim()
    .notEmpty().withMessage('Jenis hewan wajib diisi'),
  body('harga')
    .notEmpty().withMessage('Harga wajib diisi')
    .isInt({ min: 1, max: 2147483647 }).withMessage('Harga harus berupa angka bulat lebih dari 0')
    .toInt(),
  body('tanggal_lahir')
    .optional({ values: 'falsy' })
    .matches(/^\d{4}-\d{2}-\d{2}$/).withMessage('Format tanggal lahir harus YYYY-MM-DD')
    .isDate({ format: 'YYYY-MM-DD', strictMode: true }).withMessage('Tanggal lahir tidak valid'),
  body('status')
    .optional({ values: 'falsy' })
    .isIn(['tersedia', 'terjual']).withMessage("Status harus 'tersedia' atau 'terjual'")
];

exports.createHewan = hewanBodyRules;
exports.updateHewan = hewanBodyRules;
