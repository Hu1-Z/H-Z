package com.atsuishio.superbwarfare.client.overlay.components

public final val LEFT_TOP: AnchorPoint = AnchorPoint({ it: Float ->
   0.0F
}, { it: Float ->
   0.0F
}, { it: Float ->
   0.0F
}, { it: Float ->
   0.0F
})

public final val LEFT_BOTTOM: AnchorPoint = AnchorPoint({ it: Float ->
   0.0F
}, { it: Float ->
   it
}, { it: Float ->
   0.0F
}, { it: Float ->
   -it
})

public final val RIGHT_TOP: AnchorPoint = AnchorPoint({ it: Float ->
   it
}, { it: Float ->
   0.0F
}, { it: Float ->
   -it
}, { it: Float ->
   0.0F
})

public final val RIGHT_BOTTOM: AnchorPoint = AnchorPoint({ it: Float ->
   it
}, { it: Float ->
   it
}, { it: Float ->
   -it
}, { it: Float ->
   -it
})

public final val CENTER_TOP: AnchorPoint = AnchorPoint({ it: Float ->
   it / 2
}, { it: Float ->
   0.0F
}, { it: Float ->
   -it / 2
}, { it: Float ->
   0.0F
})

public final val CENTER_BOTTOM: AnchorPoint = AnchorPoint({ it: Float ->
   it / 2
}, { it: Float ->
   it
}, { it: Float ->
   -it / 2
}, { it: Float ->
   -it
})

public final val LEFT_CENTER: AnchorPoint = AnchorPoint({ it: Float ->
   0.0F
}, { it: Float ->
   it / 2
}, { it: Float ->
   0.0F
}, { it: Float ->
   -it / 2
})

public final val RIGHT_CENTER: AnchorPoint = AnchorPoint({ it: Float ->
   it
}, { it: Float ->
   it / 2
}, { it: Float ->
   -it
}, { it: Float ->
   -it / 2
})

public final val CENTER: AnchorPoint = AnchorPoint({ it: Float ->
   it / 2
}, { it: Float ->
   it / 2
}, { it: Float ->
   it / 2
}, { it: Float ->
   it / 2
})
