/* Copyright (C) 2026 James R. Pfeifer. All rights reserved.
 * DO NOT ALTER OR REMOVE COPYRIGHT NOTICES OR THIS FILE HEADER.
 *
 * This code is free software; you can redistribute it and/or modify it
 * under the terms of the GNU General Public License version 2 only, as
 * published by the Free Software Foundation.
 *
 * This code is distributed in the hope that it will be useful, but
 * WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the GNU
 * General Public License for more details (a copy is included in the
 * LICENSE file that accompanied this code).
 *
 * You should have received a copy of the GNU General Public License
 * along with this work.  If not, write to the Free Software Foundation,
 * Inc., 51 Franklin Street, Fifth Floor, Boston, MA 02110-1301 USA.
 * 
 * Linking this library statically or dynamically with other modules is
 * making a combined work based on this library.  Thus, the terms and
 * conditions of the GNU General Public License cover the whole
 * combination.
 *
 * As a special exception, the copyright holders of this library give you
 * permission to link this library with independent modules to produce an
 * executable, regardless of the license terms of these independent
 * modules, and to copy and distribute the resulting executable under
 * terms of your choice, provided that you also meet, for each linked
 * independent module, the terms and conditions of the license of that
 * module.  An independent module is a module which is not derived from
 * or based on this library.  If you modify this library, you may extend
 * this exception to your version of the library, but you are not
 * obligated to do so.  If you do not wish to do so, delete this
 * exception statement from your version.
 *
 * Please contact James Pfeifer at james@pfeifdom.net if you need additional
 * information or have any questions.
 */

package net.pfeifdom.java.util;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.nio.BufferOverflowException;
import java.nio.BufferUnderflowException;
import java.nio.ByteBuffer;
import java.nio.LongBuffer;
import java.nio.ReadOnlyBufferException;
import java.util.Arrays;

/**
 * A BitString that is backed by an array of longs. A LongBitString can also be
 * bound to a LongBuffer (see {@link #bindTo(LongBuffer)} or
 * {@link #bindTo(LongBuffer, BufferMode)}).
 * 
 * @author James Pfeifer
 * @since 1.1
 * @since JDK 1.8
 *
 */
public class LongBitString extends BitString {
    
    private static final long serialVersionUID = -2708453565589332571L;
    
    /**
     * Returns the number of bits represented by the specified number of longs.
     * 
     * @param longCount the number of longs
     * @return the number of bits represented by the specified number of longs
     */
    @Override
    public int bitCount(int longCount) {
        return longCount << ADDRESS_BITS_PER_LONG;
    }
    
    static int arrayLength(int bitCount) {
        return longCount(bitCount);
    }
    
    /**
     * The storage area to contain the bits.
     */
    private long[] backingArray;

    /**
     * Creates a new {@code LongBitString} of length 0. The capacity of the new
     * {@code LongBitString} will equal Long.SIZE (64 bits).
     */
    public LongBitString() {
        super(0);
        initBackingArray(Long.SIZE);
     }

     /**
      * Creates a new {@code LongBitString} with the specified length. The capacity of
      * the new {@code LongBitString} will equal the nearest multiple of Long.SIZE (64
      * bits) greater than or equal to the length. All bits are initially set to
      * {@code ZERO}.
      *
      * @param length the initial length of the new {@code BitString}
      * @throws IllegalArgumentException if the specified length is negative
      */
    public LongBitString(int length) {
        super(length);
        initBackingArray(length);
    }
    
    /**
     * Creates a new {@code LongBitString} with the specified length and capacity. The
     * specified capacity must be equal to or greater than the specified length. The
     * actual capacity is rounded up to the nearest multiple of Long.SIZE (64
     * bits). All bits are initially set to {@code ZERO}.
     * 
     * @param length   the initial length of the new {@code BitString}
     * @param capacity the initial capacity of the new {@code BitString}
     * @throws IllegalArgumentException if the specified length is negative, or if
     *                                  the specified capacity is less than the
     *                                  length
     */
    public LongBitString(int length, int capacity) {
        super(length);
        if (capacity < length) {
            throw new IllegalArgumentException("capacity (" + capacity + ") < length (" + length + ")");
        }
        initBackingArray(capacity);
    }
    
    /**
     * Creates a bit string using longs as the internal representation.
     */
    LongBitString(long[] backingArray, int length) {
        super(length);
        this.backingArray = backingArray;
    }
    
    @Override
    LongBitString newBitString(int length) {
        return new LongBitString(length);
    }

    private void initBackingArray(int capacity) {
        this.backingArray = new long[arrayLength(capacity)];
    }
    
    @Override
    void resizeBackingArray(int length) {
        final int newArrayLength = arrayLength(length);
        if (newArrayLength == backingArray.length) return;
        backingArray = Arrays.copyOf(backingArray, newArrayLength);
    }
    
    @Override
    public int capacity() {
        return backingArray.length > MAX_WHOLE_LONGS
                ? Integer.MAX_VALUE
                : backingArray.length * Long.SIZE;
    }
    
    /**
     * Cloning this {@code BitString} produces a new {@code BitString}
     * that is equal to it.
     * The clone of the bit set is another bit string that has exactly the
     * same bits set to {@code true} as this bit string.
     *
     * @return a clone of this bit string
     */
    @Override
    public LongBitString clone() {
        LongBitString clone = (LongBitString) super.clone();
        clone.backingArray = backingArray.clone();
        return clone;
    }
    
    /**
     * Returns a LongBitString containing the single supplied bit.
     * <p>
     * The length of the new BitString will equal 1. The capacity will be just large
     * enough to accommodate the length.
     * 
     * @param booleanValue the supplied bit
     * @return a ByteBitString containing the single supplied bit
     */
    public static LongBitString valueOf(boolean booleanValue) {
        return new LongBitString(packBooleans(new boolean[] {booleanValue}), 1);
    }
    
    /**
     * Returns a LongBitString containing all the bits in the given array of
     * booleans.
     * <p>
     * More precisely, <br>
     * {@code LongBitString.valueOf(booleans).getBit(n) == booleans[n]}<br>
     * for all {@code n < booleans.length}.
     * <p>
     * The length of the new BitString will equal the length of the array. The
     * capacity will be just large enough to accommodate the length.
     *
     * @param booleans an array of booleans representing a sequence of bits to be
     *                 used as the initial bits of the new LongBitString
     * @return a LongBitString containing all the bits in the array of booleans
     */
    public static LongBitString valueOf(boolean[] booleans) {
        return new LongBitString(packBooleans(booleans), booleans.length);
    }
    
    /**
     * Returns a LongBitString containing all the bits in the given byte.
     * <p>
     * More precisely, <br>
     * {@code LongBitString.valueOf(byteValue).getBit(n) == (byteValue & (0x80>>>n)) != 0)}<br>
     * for all {@code n < 8}.
     * <p>
     * The length of the new BitString will equal 8. The capacity will be just large
     * enough to accommodate the length.
     * 
     * @param byteValue a byte representing a sequence of bits to be used as the
     *                  initial bits of the new LongBitString
     * @return a LongBitString containing all the bits in the given byte
     */
    public static LongBitString valueOf(byte byteValue) {
        return new LongBitString(packBytes(new byte[] {byteValue}), Byte.SIZE);
    }
    
    /**
     * Returns a LongBitString containing all the bits in the given array of bytes.
     * <p>
     * More precisely, <br>
     * {@code LongBitString.valueOf(bytes).getBit(n) == ((bytes[n/8] & (0x80>>>(n%8))) != 0)}<br>
     * for all {@code n < 8 * bytes.length}.
     * <p>
     * The length of the new BitString will equal the length of the array x 8. The
     * capacity will be just large enough to accommodate the length.
     *
     * @param bytes an array of bytes representing a sequence of bits to be used as
     *              the initial bits of the new LongBitString
     * @return a LongBitString containing all the bits in the array of bytes
     */
    public static LongBitString valueOf(byte[] bytes) {
        if (bytes.length > MAX_WHOLE_BYTES) throw new IllegalArgumentException("byte array is too large");
        final int length = bytes.length * Byte.SIZE;
        return new LongBitString(packBytes(bytes), length);
    }
    
    /**
     * Returns a LongBitString containing all the bits in the given character.
     * <p>
     * More precisely, <br>
     * {@code LongBitString.valueOf(charValue).getBit(n) == (charValue & (0x8000>>>n)) != 0)}<br>
     * for all {@code n < 16}.
     * <p>
     * The length of the new BitString will equal 16. The capacity will be just
     * large enough to accommodate the length.
     * 
     * @param charValue a character representing a sequence of bits to be used as
     *                  the initial bits of the new LongBitString
     * @return a LongBitString containing all the bits in the given character
     */
    public static LongBitString valueOf(char charValue) {
        return new LongBitString(packChars(new char[] {charValue}), Character.SIZE);
    }
    
    /**
     * Returns a LongBitString containing all the bits in the given array of
     * characters.
     * <p>
     * More precisely, <br>
     * {@code LongBitString.valueOf(chars).getBit(n) == ((chars[n/16] & (0x8000>>>(n%16))) != 0)}<br>
     * for all {@code n < 16 * chars.length}.
     * <p>
     * The length of the new BitString will equal the length of the array x 16. The
     * capacity will be just large enough to accommodate the length.
     *
     * @param chars an array of characters representing a sequence of bits to be
     *              used as the initial bits of the new LongBitString
     * @return a LongBitString containing all the bits in the array of characters
     */
    public static LongBitString valueOf(char[] chars) {
        if (chars.length > MAX_WHOLE_CHARS) throw new IllegalArgumentException("char array is too large");
        final int length = chars.length * Character.SIZE;
        return new LongBitString(packChars(chars), length);
    }
    
    /**
     * Returns a LongBitString containing all the bits in the given double.
     * <p>
     * More precisely, <br>
     * {@code LongBitString.valueOf(doubleValue).getBit(n) == (doubleValue & (0x8000000000000000L>>>n)) != 0)}<br>
     * for all {@code n < 64}.
     * <p>
     * The length of the new BitString will equal 64. The capacity will be just
     * large enough to accommodate the length.
     * 
     * @param doubleValue a double representing a sequence of bits to be used as the
     *                    initial bits of the new LongBitString
     * @return a LongBitString containing all the bits in the given double
     */
    public static LongBitString valueOf(double doubleValue) {
        return new LongBitString(packDoubles(new double[] {doubleValue}), Double.SIZE);
    }
    
    /**
     * Returns a LongBitString containing all the bits in the given array of
     * doubles.
     * <p>
     * More precisely, <br>
     * {@code LongBitString.valueOf(doubles).getBit(n) == ((doubles[n/64] & (0x8000000000000000L>>>(n%64))) != 0)}<br>
     * for all {@code n < 64 * doubles.length}.
     * <p>
     * The length of the new BitString will equal the length of the array x 64. The
     * capacity will be just large enough to accommodate the length.
     *
     * @param doubles an array of doubles representing a sequence of bits to be used
     *                as the initial bits of the new LongBitString
     * @return a LongBitString containing all the bits in the array of doubles
     */
    public static LongBitString valueOf(double[] doubles) {
        if (doubles.length > MAX_WHOLE_DOUBLES) throw new IllegalArgumentException("double array is too large");
        final int length = doubles.length * Double.SIZE;
        return new LongBitString(packDoubles(doubles), length);
    }
    
    /**
     * Returns a LongBitString containing all the bits in the given float.
     * <p>
     * More precisely, <br>
     * {@code LongBitString.valueOf(floatValue).getBit(n) == (floatValue & (0x80000000>>>n)) != 0)}<br>
     * for all {@code n < 32}.
     * <p>
     * The length of the new BitString will equal 32. The capacity will be just
     * large enough to accommodate the length.
     * 
     * @param floatValue a float representing a sequence of bits to be used as the
     *                   initial bits of the new LongBitString
     * @return a LongBitString containing all the bits in the given float
     */
    public static LongBitString valueOf(float floatValue) {
        return new LongBitString(packFloats(new float[] {floatValue}), Float.SIZE);
    }
    
    /**
     * Returns a LongBitString containing all the bits in the given array of floats.
     * <p>
     * More precisely, <br>
     * {@code LongBitString.valueOf(floats).getBit(n) == ((floats[n/32] & (0x80000000>>>(n%32))) != 0)}<br>
     * for all {@code n < 32 * floats.length}.
     * <p>
     * The length of the new BitString will equal the length of the array x 32. The
     * capacity will be just large enough to accommodate the length.
     *
     * @param floats an array of floats representing a sequence of bits to be used
     *               as the initial bits of the new LongBitString
     * @return a LongBitString containing all the bits in the array of floats
     */
    public static LongBitString valueOf(float[] floats) {
        if (floats.length > MAX_WHOLE_FLOATS) throw new IllegalArgumentException("float array is too large");
        final int length = floats.length * Float.SIZE;
        return new LongBitString(packFloats(floats), length);
    }
    
    /**
     * Returns a LongBitString containing all the bits in the given integer.
     * <p>
     * More precisely, <br>
     * {@code LongBitString.valueOf(intValue).getBit(n) == (intValue & (0x80000000>>>n)) != 0)}<br>
     * for all {@code n < 32}.
     * <p>
     * The length of the new BitString will equal 32. The capacity will be just
     * large enough to accommodate the length.
     * 
     * @param intValue an integer representing a sequence of bits to be used as the
     *                 initial bits of the new LongBitString
     * @return a LongBitString containing all the bits in the given integer
     */
    public static LongBitString valueOf(int intValue) {
        return new LongBitString(packInts(new int[] {intValue}), Integer.SIZE);
    }
    
    /**
     * Returns a LongBitString containing all the bits in the given array of
     * integers.
     * <p>
     * More precisely, <br>
     * {@code LongBitString.valueOf(ints).getBit(n) == ((ints[n/32] & (0x80000000>>>(n%32))) != 0)}<br>
     * for all {@code n < 32 * ints.length}.
     * <p>
     * The length of the new BitString will equal the length of the array x 32. The
     * capacity will be just large enough to accommodate the length.
     *
     * @param ints an array of integers representing a sequence of bits to be used
     *             as the initial bits of the new LongBitString
     * @return a LongBitString containing all the bits in the array of integers
     */
    public static LongBitString valueOf(int[] ints) {
        if (ints.length > MAX_WHOLE_INTS) throw new IllegalArgumentException("int array is too large");
        final int length = ints.length * Integer.SIZE;
        return new LongBitString(packInts(ints), length);
    }
    
    /**
     * Returns a LongBitString containing all the bits in the given long.
     * <p>
     * More precisely, <br>
     * {@code LongBitString.valueOf(longValue).getBit(n) == (longValue & (0x8000000000000000L>>>n)) != 0)}<br>
     * for all {@code n < 64}.
     * <p>
     * The length of the new BitString will equal 64. The capacity will be just
     * large enough to accommodate the length.
     * 
     * @param longValue a long representing a sequence of bits to be used as the
     *                  initial bits of the new LongBitString
     * @return a LongBitString containing all the bits in the given long
     */
    public static LongBitString valueOf(long longValue) {
        return new LongBitString(new long[] {longValue}, Long.SIZE);
    }
    
    /**
     * Returns a LongBitString containing all the bits in the given array of longs.
     * <p>
     * More precisely, <br>
     * {@code LongBitString.valueOf(longs).getBit(n) == ((longs[n/64] & (0x8000000000000000L>>>(n%64))) != 0)}<br>
     * for all {@code n < 64 * longs.length}.
     * <p>
     * The length of the new BitString will equal the length of the array x 64. The
     * capacity will be just large enough to accommodate the length.
     *
     * @param longs an array of longs representing a sequence of bits to be used as
     *              the initial bits of the new LongBitString
     * @return a LongBitString containing all the bits in the array of longs
     */
    public static LongBitString valueOf(long[] longs) {
        if (longs.length > MAX_WHOLE_LONGS) throw new IllegalArgumentException("long array is too large");
        final int length = longs.length * Long.SIZE;
        return new LongBitString(Arrays.copyOf(longs, longs.length), length);
    }
    
    /**
     * Returns a LongBitString containing all the bits in the given shprt.
     * <p>
     * More precisely, <br>
     * {@code LongBitString.valueOf(shortValue).getBit(n) == (shortValue & (0x08000>>>n)) != 0)}<br>
     * for all {@code n < 16}.
     * <p>
     * The length of the new BitString will equal 16. The capacity will be just
     * large enough to accommodate the length.
     * 
     * @param shortValue a short representing a sequence of bits to be used as the
     *                   initial bits of the new LongBitString
     * @return a LongBitString containing all the bits in the given short
     */
    public static LongBitString valueOf(short shortValue) {
        return new LongBitString(packShorts(new short[] {shortValue}), Short.SIZE);
    }
    
    /**
     * Returns a LongBitString containing all the bits in the given array of shorts.
     * <p>
     * More precisely, <br>
     * {@code LongBitString.valueOf(shorts).getBit(n) == ((shorts[n/16] & (0x08000>>>(n%16))) != 0)}<br>
     * for all {@code n < 16 * shorts.length}.
     * <p>
     * The length of the new BitString will equal the length of the array x 16. The
     * capacity will be just large enough to accommodate the length.
     *
     * @param shorts an array of shorts representing a sequence of bits to be used
     *               as the initial bits of the new LongBitString
     * @return a LongBitString containing all the bits in the array of shorts
     */
    public static LongBitString valueOf(short[] shorts) {
        if (shorts.length > MAX_WHOLE_SHORTS) throw new IllegalArgumentException("short array is too large");
        final int length = shorts.length * Short.SIZE;
        return new LongBitString(packShorts(shorts), length);
    }
    
    /**
     * Returns a LongBitString containing all the bits in the given Primitive.
     * <p>
     * See the valueOf method, for each primitive type, to see how each primitive value
     * is stored in the new BitString.
     * <p>
     * The length of the new BitString will equal the size of the primitive. The
     * capacity will be just large enough to accommodate the length.
     * 
     * @param primitive a Primitive representing a sequence of bits to be used as
     *                  the initial bits of the new LongBitString
     * @return a LongBitString containing all the bits in the given Primitive
     */
    public static LongBitString valueOf(Primitive primitive) {
        final int primitiveSize = primitive.type().size();
        final LongBitString bitString = new LongBitString(primitiveSize);
        bitString.iPutPrimitiveWord(0, primitiveSize, primitive.longValue());
        return bitString;
    }
    
    /**
     * Returns a LongBitString containing all the bits in the given array of
     * Primitives.
     * <p>
     * See the valueOf method, for each primitive type, to see how each primitive value
     * is stored in the new BitString.
     * <p>
     * The length of the new BitString will equal
     * {@code Primitive.arrayCumulativeSize(primitives)}. The capacity will be just
     * large enough to accommodate the length.
     *
     * @param primitives an array of Primitives representing a sequence of bits to
     *                   be used as the initial bits of the new LongBitString
     * @return a LongBitString containing all the bits in the array of Primitives
     */
    public static LongBitString valueOf(Primitive[] primitives) {
        final long primitivesCumulativeSize = Primitive.arrayCumulativeSize(primitives);
        if (primitivesCumulativeSize > Integer.MAX_VALUE) {
            throw new IllegalArgumentException("primitive array cumulative size is too large: "
                    + primitivesCumulativeSize + " > " + Integer.MAX_VALUE);
        }
        final LongBitString bitString = new LongBitString((int)primitivesCumulativeSize);
        bitString.iPutPrimitiveArray(0, primitives);
        return bitString;
    }
    
    /**
     * Returns a LongBitString containing all the bits in the given LongBuffer
     * between the LongBuffer's position and limit.
     * <p>
     * More precisely, <br>
     * {@code LongBitString.valueOf(buffer).getBit(n) == ((buffer.get(buffer.position()+n/64) & (0x8000000000000000L>>>(n%64))) != 0)}
     * <br>
     * for all {@code n < 64 * lb.remaining()}.
     * <p>
     * The LongBuffer is not modified by this method, and no reference to the
     * LongBuffer is retained by the BitString.
     *
     * @param buffer a LongBuffer representing of a sequence of bits between its
     *               position and limit, to be used as the initial bits of the new
     *               ByteBitString
     * @return a LongBitString containing all the bits in the buffer in the
     *         specified range
     */
    public static LongBitString valueOf(LongBuffer buffer) {
        buffer = buffer.slice();
        if (buffer.remaining() > MAX_WHOLE_LONGS) throw new IllegalArgumentException("LongBuffer array is too large");
        long[] longs = new long[buffer.remaining()];
        buffer.get(longs);
        final int length = longs.length * Long.SIZE;
        return new LongBitString(longs, length);
    }

    /**
     * Returns a LongBitString containing all the bits in the given ByteBuffer
     * between the ByteBuffer's position and limit.
     * <p>
     * More precisely, <br>
     * {@code LongBitString.valueOf(buffer).getBit(n) == ((buffer.get( buffer.position()+n/8) & (0x80>>>(n%8))) != 0)}
     * <br>
     * for all {@code n < 8 * bb.remaining()}.
     * <p>
     * The ByteBuffer is not modified by this method, and no reference to the
     * ByteBuffer is retained by the BitString.
     *
     * @param buffer a ByteBuffer representing of a sequence of bits between its
     *               position and limit, to be used as the initial bits of the new
     *               BitString
     * @return a LongBitString containing all the bits in the buffer in the
     *         specified range
     */
    public static LongBitString valueOf(ByteBuffer buffer) {
        buffer = buffer.slice();
        if (buffer.remaining() > MAX_WHOLE_BYTES) throw new IllegalArgumentException("ByteBuffer array is too large");
        byte[] bytes = new byte[buffer.remaining()];
        buffer.get(bytes);
        final int length = bytes.length * Byte.SIZE;
        return new LongBitString(packBytes(bytes), length);
    }
    
    /**
     * Returns a LongBitString that is bound to a LongBuffer. The returned
     * LongBitString and the LongBuffer share the same backing array. Changes made
     * to this LongBitString are visible in the LongBuffer, and vice versa.
     * <p>
     * The BitString is initially set to ABSOLUTE mode and its length is initially
     * set to the Buffer's limit (in bits).
     * <p>
     * <strong> BitStrings bound to a Buffer Behave Differently:</strong>
     * <ul>
     * <li>The {@code setLength()} method is non destructive. Normally, the
     * {@code setLength()} method clears the additional bits when a BitString's
     * length is increased; the {@code setLength()} method for a BitString bound to
     * a Buffer does not clear any bits.
     * <li>Any attempt to read or write beyond the Buffer's limit, will result in a
     * thrown BufferUnderflowException or BufferOverflowException respectively.
     * <li>A BitString bound to a Buffer can either be in ABSOLUTE mode or RELATIVE
     * mode. In ABSOLUTE mode, offsets are relative to the beginning of the Buffer,
     * whereas in RELATIVE mode, offsets are relative to the Buffer's position.
     * </ul>
     * 
     * @param buffer the LongBuffer this LongBitString is bound to
     * @return a LongBitString that is bound to a LongBuffer
     * @throws IllegalArgumentException      If the LongBuffer's backing array is
     *                                       too large (exceeds Integer.MAX_VALUE
     *                                       bits)
     * @throws ReadOnlyBufferException       If the LongBuffer is backed by an array
     *                                       but is read-only
     * @throws UnsupportedOperationException If the LongBuffer is not backed by an
     *                                       accessible array
     */
    public static LongBitString bindTo(LongBuffer buffer) throws ReadOnlyBufferException {
        return bindTo(buffer, BufferMode.ABSOLUTE);
    }
    
    /**
     * Returns a LongBitString that is bound to a LongBuffer with the specified
     * mode. The returned LongBitString and the LongBuffer share the same backing
     * array. Changes made to this LongBitString are visible in the LongBuffer, and
     * vice versa.
     * <p>
     * If ABSOLUTE mode is specified, the length of the BitString will initially be
     * set to the Buffer's limit (in bits); if RELATIVE mode is specified, the
     * length of the BitString will initially be set to the number of bits between
     * the Buffer's current position and the Buffer's limit
     * <p>
     * <strong> BitStrings bound to a Buffer Behave Differently:</strong>
     * <ul>
     * <li>The {@code setLength()} method is non destructive. Normally, the
     * {@code setLength()} method clears the additional bits when a BitString's
     * length is increased; the {@code setLength()} method for a BitString bound to
     * a Buffer does not clear any bits.
     * <li>Any attempt to read or write beyond the Buffer's limit, will result in a
     * thrown BufferUnderflowException or BufferOverflowException respectively.
     * <li>A BitString bound to a Buffer can either be in ABSOLUTE mode or RELATIVE
     * mode. In ABSOLUTE mode, offsets are relative to the beginning of the Buffer,
     * whereas in RELATIVE mode, offsets are relative to the Buffer's position.
     * </ul>
     * 
     * @param buffer the LongBuffer this LongBitString is bound to
     * @param mode   ABSOLUTE or RELATIVE
     * @return a LongBitString that is bound to a LongBuffer
     * @throws IllegalArgumentException      If the LongBuffer's backing array is
     *                                       too large (exceeds Integer.MAX_VALUE
     *                                       bits)
     * @throws ReadOnlyBufferException       If the LongBuffer is backed by an array
     *                                       but is read-only
     * @throws UnsupportedOperationException If the LongBuffer is not backed by an
     *                                       accessible array
     */
    public static LongBitString bindTo(LongBuffer buffer, BufferMode mode) throws ReadOnlyBufferException {
        if (buffer.array().length > MAX_WHOLE_LONGS) {
            throw new IllegalArgumentException("LongBuffer's array is too large");
        }
        final int length = (mode == BufferMode.ABSOLUTE)
                        ? buffer.limit() << ADDRESS_BITS_PER_LONG
                        : buffer.remaining() << ADDRESS_BITS_PER_LONG;
        return new Buffered(buffer, mode, length);
    }
    
    @Override
    long getWord(int wordIndex) {
        assert wordIndex >= 0 && wordIndex < this.backingArray.length;
        return this.backingArray[wordIndex];
    }
    
    @Override
    void putWord(int wordIndex, long word) {
        assert wordIndex >= 0 && wordIndex < this.backingArray.length;
        backingArray[wordIndex] = word;
    }
    
    private static class Buffered extends LongBitString {

        private static final long serialVersionUID = -2259838282322916848L;

        private final LongBuffer buffer;
        
        private BufferMode mode;
        
        private Buffered(LongBuffer buffer, BufferMode mode, int length) {
            super(buffer.array(), length);
            this.buffer = buffer;
            this.mode = mode;
        }
        
        @Override
        void resizeBackingArray(int capacity) {
            if (arrayLength(capacity) == arrayLength(capacity())) return;
            throw new UnsupportedOperationException("The capacity of Buffered BitStrings cannot be changed");
        }
        
        @Override
        public LongBitString clone() {
            return LongBitString.bindTo(buffer);
        }
        
        private void writeObject(ObjectOutputStream stream) throws IOException {
            throw new java.io.InvalidObjectException("not serializable");
        }

        private void readObject(ObjectInputStream stream) throws IOException, ClassNotFoundException {
            throw new java.io.InvalidObjectException("not serializable");
        }
        
        @Override
        public boolean isBuffered() {
            return true;
        }
        
        @Override
        public LongBuffer buffer() {
            return buffer;
        }
        
        @Override
        public BufferMode bufferMode() {
            return this.mode;
        }
        
        @Override
        public void bufferSetMode(BufferMode newMode) {
            this.mode = newMode;
         }
        
        private int position() {
            if (mode == BufferMode.ABSOLUTE) return 0;
            return bitCount(buffer.position());
        }
        
        @Override
        public int capacity() {
            return bitCount(buffer.capacity()) - position();
        }
        
        @Override
        public void setLength(int newLength) {
            if (newLength == this.length()) return;
            if (newLength < 0) throw new IllegalArgumentException("specified length is negative: " + newLength);
            iSetLength(newLength);
        }
        
        @Override
        int offset(int bitIndex) {
            return bitIndex - bitIndex(position(), 0);
        }
        
        @Override
        int bitIndex(int offset) {
            if (offset > Integer.MAX_VALUE - position()) throw new BufferOverflowException();
            return bitIndex(position(), offset);
        }
        
        int bitIndex(int position, int offset) {
            return super.bitIndex(bitCount(buffer.arrayOffset()) + position) + offset;
        }
        
        @Override
        long getWord(int wordIndex) {
            if (wordIndex > wordIndex(bitIndex(0, bitCount(buffer.limit())))) throw new BufferUnderflowException();
            return super.getWord(wordIndex);
        }
        
        @Override
        void putWord(int wordIndex, long word) {
            if (wordIndex > wordIndex(bitIndex(0, bitCount(buffer.limit())))) throw new BufferOverflowException();
            super.putWord(wordIndex, word);
        }
        
    }

}
