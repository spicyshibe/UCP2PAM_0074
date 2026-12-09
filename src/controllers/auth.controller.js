const AuthService = require('../services/auth.service');

exports.register = async (req, res, next) => {
  try {
    const user = await AuthService.register(req.body);
    res.status(201).json({
      success: true,
      message: 'Registrasi Berhasil',
      data: user
    });
  } catch (error) {
    next(error);
  }
};

exports.login = async (req, res, next) => {
  try {
    const { email, password } = req.body;
    const result = await AuthService.login(email, password);
    res.status(200).json({
      success: true,
      message: 'Login Berhasil',
      ...result
    });
  } catch (error) {
    next(error);
  }
};
