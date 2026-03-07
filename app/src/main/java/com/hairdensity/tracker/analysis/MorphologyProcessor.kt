package com.hairdensity.tracker.analysis

object MorphologyProcessor {

    fun erode(binary: BooleanArray, width: Int, height: Int, kernelSize: Int = 3): BooleanArray {
        val radius = kernelSize / 2
        val result = BooleanArray(binary.size)

        for (y in 0 until height) {
            for (x in 0 until width) {
                var allTrue = true
                outer@ for (ky in -radius..radius) {
                    for (kx in -radius..radius) {
                        val ny = y + ky
                        val nx = x + kx
                        if (ny in 0 until height && nx in 0 until width) {
                            if (!binary[ny * width + nx]) {
                                allTrue = false
                                break@outer
                            }
                        } else {
                            allTrue = false
                            break@outer
                        }
                    }
                }
                result[y * width + x] = allTrue
            }
        }

        return result
    }

    fun dilate(binary: BooleanArray, width: Int, height: Int, kernelSize: Int = 3): BooleanArray {
        val radius = kernelSize / 2
        val result = BooleanArray(binary.size)

        for (y in 0 until height) {
            for (x in 0 until width) {
                var anyTrue = false
                outer@ for (ky in -radius..radius) {
                    for (kx in -radius..radius) {
                        val ny = y + ky
                        val nx = x + kx
                        if (ny in 0 until height && nx in 0 until width) {
                            if (binary[ny * width + nx]) {
                                anyTrue = true
                                break@outer
                            }
                        }
                    }
                }
                result[y * width + x] = anyTrue
            }
        }

        return result
    }

    fun open(binary: BooleanArray, width: Int, height: Int, kernelSize: Int = 3): BooleanArray {
        return dilate(erode(binary, width, height, kernelSize), width, height, kernelSize)
    }

    fun close(binary: BooleanArray, width: Int, height: Int, kernelSize: Int = 3): BooleanArray {
        return erode(dilate(binary, width, height, kernelSize), width, height, kernelSize)
    }
}
