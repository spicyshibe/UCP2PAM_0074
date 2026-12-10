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
  static async create(payload, accountId) {
    const t = await db.sequelize.transaction();
    try {
      const hewan = await db.Hewan.create(
        {
          ...pickHewanPayload(payload),
          accountId
        },
        { transaction: t }
      );
      await t.commit();
      return hewan;
    } catch (error) {
      await t.rollback();
      throw error;
    }
  }

  static async getAll(accountId) {
    return await db.Hewan.findAll({
      where: { accountId },
      order: [['createdAt', 'DESC']]
    });
  }

  static async getById(id, accountId, transaction = null) {
    const hewan = await db.Hewan.findByPk(id, { transaction });
    if (!hewan) {
      throw new AppError('Hewan tidak ditemukan', 404);
    }
    if (hewan.accountId !== accountId) {
      throw new AppError('Anda tidak memiliki akses ke data hewan ini', 403);
    }
    return hewan;
  }

  static async update(id, payload, accountId) {
    const t = await db.sequelize.transaction();
    try {
      const hewan = await this.getById(id, accountId, t);
      const updatedHewan = await hewan.update(pickHewanPayload(payload), { transaction: t });
      await t.commit();
      return updatedHewan;
    } catch (error) {
      await t.rollback();
      throw error;
    }
  }

  static async delete(id, accountId) {
    const t = await db.sequelize.transaction();
    try {
      const hewan = await this.getById(id, accountId, t);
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
