const express = require('express');
const router = express.Router();
const hewanController = require('../../controllers/hewan.controller');
const { authenticate, authorize } = require('../../middlewares/auth.middleware');
const hewanVal = require('../../validations/hewan.validation');
const validate = require('../../middlewares/validate.middleware');

router.use(authenticate, authorize);

router.get('/', hewanController.getMany);
router.get('/:id', hewanVal.idParam, validate, hewanController.getOne);
router.post('/', hewanVal.createHewan, validate, hewanController.create);
router.put('/:id', hewanVal.idParam, hewanVal.updateHewan, validate, hewanController.update);
router.delete('/:id', hewanVal.idParam, validate, hewanController.remove);

module.exports = router;
