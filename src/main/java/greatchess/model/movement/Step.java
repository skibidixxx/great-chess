package greatchess.model.movement;

/**
 * Смещение по доске: направление скольжения или прыжок.
 *
 * @param files на сколько вертикалей (вправо — плюс)
 * @param ranks на сколько горизонталей (вверх — плюс)
 */
public record Step(int files, int ranks) {
}
