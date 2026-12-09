const { db } = require('../models');
const AppError = require('../utils/appError');

const pickHewanPayload = (payload) => {
  const sanitized = {
    nama: payload.nama,
    jenis: payload.jenis,
    tanggal_lahir: payload.tanggal_lahir ? payload.tanggal_lahir : null,
    harga: payload.harga
  };

  if (payload.status) {
    sanitized.status = payload.status;
  }

  return sanitized;
};

class HewanService {
  static async create(payload) {
    const t = await db.sequelize.transaction();
    try {
      const hewan = await db.Hewan.create(pickHewanPayload(payload), { transaction: t });
      await t.commit();
      return hewan;
    } catch (error) {
      await t.rollback();
      throw error;
    }
  }

  static async getAll() {
    return await db.Hewan.findAll({
      order: [['createdAt', 'DESC']]
    });
  }

  static async getById(id, transaction = null) {
    const hewan = await db.Hewan.findByPk(id, { transaction });
    if (!hewan) {
      throw new AppError('Hewan tidak ditemukan', 404);
    }
    return hewan;
  }

  static async update(id, payload) {
    const t = await db.sequelize.transaction();
    try {
      const hewan = await this.getById(id, t);
      const updatedHewan = await hewan.update(pickHewanPayload(payload), { transaction: t });
      await t.commit();
      return updatedHewan;
    } catch (error) {
      await t.rollback();
      throw error;
    }
  }

  static async delete(id) {
    const t = await db.sequelize.transaction();
    try {
      const hewan = await this.getById(id, t);
      await hewan.destroy({ transaction: t });
      await t.commit();
      return { message: 'Data hewan berhasil dihapus' };
    } catch (error) {
      await t.rollback();
      throw error;
    }
  }
}

module.exports = HewanService;
