package common.engine

object SoundEvents {
    var onCardPlay: () -> Unit = {}
    var onBoutClear: () -> Unit = {}
    var onTakeCards: () -> Unit = {}
    var onOverload: () -> Unit = {}
    var onRoundStart: () -> Unit = {}
    var onRoundWin: () -> Unit = {}
}
