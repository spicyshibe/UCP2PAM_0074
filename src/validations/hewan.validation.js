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
    .trim()
    .notEmpty().withMessage('Tanggal lahir wajib diisi')
    .matches(/^\d{4}-\d{2}-\d{2}$/).withMessage('Format tanggal lahir harus YYYY-MM-DD')
    .isDate({ format: 'YYYY-MM-DD', strictMode: true }).withMessage('Tanggal lahir tidak valid')
    .custom((value) => {
      const now = new Date();
      const today = `${now.getFullYear()}-${String(now.getMonth() + 1).padStart(2, '0')}-${String(now.getDate()).padStart(2, '0')}`;
      if (value > today) {
        throw new Error('Tanggal lahir tidak boleh melebihi hari ini');
      }
      return true;
    }),
  body('status')
    .optional({ values: 'falsy' })
    .isIn(['tersedia', 'terjual']).withMessage("Status harus 'tersedia' atau 'terjual'")
];

exports.createHewan = hewanBodyRules;
exports.updateHewan = hewanBodyRules;
