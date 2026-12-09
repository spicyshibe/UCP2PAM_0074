const express = require('express');
const router = express.Router();
const hewanController = require('../../controllers/hewan.controller');
const { authenticate, authorize } = require('../../middlewares/auth.middleware');

router.use(authenticate, authorize);

router.get('/', hewanController.getMany);
router.get('/:id', hewanController.getOne);
router.post('/', hewanController.create);
router.put('/:id', hewanController.update);
router.delete('/:id', hewanController.remove);

module.exports = router;
