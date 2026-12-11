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

/**
 * A ByteBitString that is bound to a ByteBuffer.
 * This BufferedByteBitString and the bound ByteBuffer share the same backing array of bytes.
 * Changes made to this BufferedByteBitString are visible in the ByteBuffer, and vice versa.
 * <p>
 * <strong> Different Behavior:</strong>
 * The {@code setLength()} method is not destructive. Normally, the {@code setLength()} method
 * clears the additional bits if the BitString's length is increased; the {@code setLength()} method
 * for a BufferedBitString does not clear any bits.
 *  
 * Any attempt to read or write beyond the Buffer's limit, will result in a thrown
 * BufferUnderflowException or BufferOverflowException respectively.
 * 
 * A BufferedBitString can either be in ABSOLUTE mode or RELATIVE mode. In ABSOLUTE mode,
 * offsets are relative to the beginning of the Buffer, whereas in RELATIVE mode, offsets
 * are relative to the Buffer's position.
 * 
 * @author James Pfeifer
 * @since 1.1
 * @since JDK 1.8
 *
 */
public class BufferedByteBitString extends ByteBitString implements BufferedBitString {
    
    /**
     * 
     */
    private static final long serialVersionUID = -4473224767145978262L;
    
    private static final int ADDRESS_BITS = ADDRESS_BITS_PER_BYTE;
    
    private final ByteBuffer buffer;
    
    private Mode mode;
    
    /**
     * Creates a new BufferedByteBitString from the specified ByteBuffer. The
     * specified ByteBuffer must be backed by an Array. Also, the ByteBuffer's array
     * length can not exceed {@code Integer.MAX_VALUE / Byte.SIZE}.
     * <p>
     * The length of the new BitString will initially be set to the buffer's limit
     * (in bits). The mode of the new BitString will be ABSOLUTE.
     * 
     * @param bb the ByteBuffer
     * @throws IllegalArgumentException if the buffer's array is too large
     */
    public BufferedByteBitString(ByteBuffer bb) {
        this(bb, Mode.ABSOLUTE);
    }
    
    /**
     * Creates a new BufferedByteBitString, with the specified mode, from the
     * specified ByteBuffer. The specified ByteBuffer must be backed by an Array.
     * Also, the ByteBuffer's array length can not exceed
     * {@code Integer.MAX_VALUE / Byte.SIZE}.
     * <p>
     * If ABSOLUTE mode is specified, the length of the new BitString will initially
     * be set to the buffer's limit (in bits); otherwise, the length of the new
     * BitString will be set to the distance (in bits) between the buffer's current
     * position and the buffer's limit.
     * 
     * @param bb   the ByteBuffer
     * @param mode ABSOLUTE or RELATIVE
     * @throws IllegalArgumentException if the buffer's array is too large
     */
    public BufferedByteBitString(ByteBuffer bb, Mode mode) {
        super(bb.array(), mode == Mode.ABSOLUTE
                            ? bb.limit() << ADDRESS_BITS
                            : bb.remaining() << ADDRESS_BITS);
        this.buffer = bb;
        this.mode = mode;
        if (bb.array().length > MAX_WHOLE_BYTES) {
            throw new IllegalArgumentException("ByteBuffer's array is too large");
        }
    }
    
    @Override
    public Mode mode() {
        return this.mode;
    }
    
    @Override
    public void setMode(Mode newMode) {
        this.mode = newMode;
     }
    
    @Override
    void resizeBackingArray(int capacity) {
        if (capacity == capacity()) return;
        throw new UnsupportedOperationException("The capacity of Buffered BitStrings cannot be changed");
    }
    
    @Override
    public BufferedByteBitString clone() {
        return new BufferedByteBitString(buffer);
    }
    
    /**
     * Returns {@code true}.
     * 
     * @return {@code true}
     */
    @Override
    public boolean isBuffered() {
        return true;
    }
    
    private void writeObject(ObjectOutputStream stream)
        throws IOException {
        throw new java.io.InvalidObjectException("not serializable");
    }

    private void readObject(ObjectInputStream stream)
        throws IOException, ClassNotFoundException {
        throw new java.io.InvalidObjectException("not serializable");
    }
    
    /**
     * Returns the buffer bound to this BitString.
     * 
     * @return the buffer bound to this BitString
     */
    @Override
    public ByteBuffer buffer() {
        return buffer;
    }
    
    private int bufferArrayOffset() {
        return buffer.arrayOffset() << ADDRESS_BITS;
    }
    
    /**
     * Returns the buffer's position in bits.
     * 
     * @return the buffer's position in bits
     */
    public int bufferPosition() {
        return buffer.position() << ADDRESS_BITS;
    }
    
    @Override
    public int position() {
        if (mode == Mode.ABSOLUTE) return 0;
        return bufferPosition();
    }
    
    /**
     * Returns the buffer's remaining size in bits.
     * 
     * @return the buffer's remaining size in bits
     */
    public int bufferRemaining() {
        return buffer.remaining() << ADDRESS_BITS;
    }
    
    /**
     * Returns the buffer's limit in bits.
     * 
     * @return the buffer's limit in bits
     */
    @Override
    public int limit() {
        return buffer.limit() << ADDRESS_BITS;
    }
    
    /**
     * Returns the buffer's capacity in bits.
     * 
     * @return the buffer's capacity in bits
     */
    private int bufferCapacity() {
        return buffer.capacity() << ADDRESS_BITS;
    }
    
    @Override
    public int capacity() {
        return bufferCapacity() - position();
    }
    
    @Override
    int baseLength() {
        return length();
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
        return super.bitIndex(bufferArrayOffset() + position) + offset;
    }
    
    @Override
    long getWord(int wordIndex) {
        if (wordIndex > wordIndex(bitIndex(0, limit()))) throw new BufferUnderflowException();
        return super.getWord(wordIndex);
    }
    
    @Override
    void putWord(int wordIndex, long word) {
        if (wordIndex > wordIndex(bitIndex(0, limit()))) throw new BufferOverflowException();
        super.putWord(wordIndex, word);
    }

}
