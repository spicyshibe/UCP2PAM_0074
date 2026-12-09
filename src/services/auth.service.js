const { db } = require('../models');
const { Op } = require('sequelize');
const bcrypt = require('bcrypt');
const jwt = require('jsonwebtoken');
const AppError = require('../utils/appError');

class AuthService {
  static async register(data) {
    const email = data.email.trim().toLowerCase();
    const username = data.username.trim();
    const t = await db.sequelize.transaction();

    try {
      const existingUser = await db.Account.findOne({
        where: {
          [Op.or]: [
            { email },
            { username }
          ]
        },
        transaction: t,
        lock: true
      });

      if (existingUser) {
        if (existingUser.email === email) {
          throw new AppError('Email sudah digunakan', 409);
        }
        if (existingUser.username === username) {
          throw new AppError('Username sudah digunakan', 409);
        }
      }

      const hashedPassword = await bcrypt.hash(data.password, 10);

      const user = await db.Account.create({
        username,
        email,
        password: hashedPassword
      }, { transaction: t });

      await t.commit();

      const userJson = user.toJSON();
      delete userJson.password;
      return userJson;
    } catch (error) {
      await t.rollback();
      throw error;
    }
  }

  static async login(email, password) {
    const normalizedEmail = email.trim().toLowerCase();
    const user = await db.Account.findOne({ where: { email: normalizedEmail } });
    if (!user) {
      throw new AppError('User tidak ditemukan', 401);
    }

    const isMatch = await bcrypt.compare(password, user.password);
    if (!isMatch) {
      throw new AppError('Password salah', 401);
    }

    const token = jwt.sign(
      { id: user.id, username: user.username },
      process.env.JWT_SECRET,
      { expiresIn: '1d' }
    );

    return {
      token,
      user: {
        id: user.id,
        username: user.username
      }
    };
  }
}

module.exports = AuthService;
