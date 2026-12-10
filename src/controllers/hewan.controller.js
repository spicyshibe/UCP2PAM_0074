const HewanService = require('../services/hewan.service');

exports.getMany = async (req, res, next) => {
  try {
    const data = await HewanService.getAll(req.user.id);
    res.status(200).json({
      success: true,
      message: 'Data berhasil diambil!',
      data
    });
  } catch (err) {
    next(err);
  }
};

exports.getOne = async (req, res, next) => {
  try {
    const data = await HewanService.getById(req.params.id, req.user.id);
    res.status(200).json({
      success: true,
      message: 'Data berhasil diambil!',
      data
    });
  } catch (err) {
    next(err);
  }
};

exports.create = async (req, res, next) => {
  try {
    const data = await HewanService.create(req.body, req.user.id);
    res.status(201).json({
      success: true,
      message: 'Data berhasil ditambahkan!',
      data
    });
  } catch (err) {
    next(err);
  }
};

exports.update = async (req, res, next) => {
  try {
    const data = await HewanService.update(req.params.id, req.body, req.user.id);
    res.status(200).json({
      success: true,
      message: 'Update berhasil',
      data
    });
  } catch (err) {
    next(err);
  }
};

exports.remove = async (req, res, next) => {
  try {
    const result = await HewanService.delete(req.params.id, req.user.id);
    res.status(200).json({
      success: true,
      ...result
    });
  } catch (err) {
    next(err);
  }
};
