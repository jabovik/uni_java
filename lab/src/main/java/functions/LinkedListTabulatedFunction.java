package functions;

import java.io.Externalizable;
import java.io.IOException;
import java.io.ObjectInput;
import java.io.ObjectOutput;
import java.util.Iterator;
import java.util.NoSuchElementException;

public class LinkedListTabulatedFunction implements TabulatedFunction, Externalizable {
    private int pointsCount;
    private FunctionNode head;
    private FunctionNode currentNode;
    private int currentIndex;

    private class FunctionNode {
        private FunctionNode prev, next;
        private FunctionPoint val;

        private FunctionNode() {
            val = null;
            prev = null;
            next = null;
        }

        private FunctionNode(FunctionPoint point) {
            val = point;
            prev = null;
            next = null;
        }
    }

    public LinkedListTabulatedFunction(double leftX, double rightX, int pointsCount) {
        if (leftX >= rightX) {
            throw new IllegalArgumentException("Left border is " + leftX + ", bigger than right " + rightX);
        }
        if (pointsCount < 2) {
            throw new IllegalArgumentException(pointsCount + " points given, 2 required");
        }
        head = new FunctionNode();
        head.next = head;
        head.prev = head;
        double step = (rightX - leftX) / (pointsCount - 1);
        resetCache();
        for (int i = 0; i < pointsCount; i++) {
            addNodeToTail().val = new FunctionPoint(leftX + step * i, 0);
        }
    }

    public LinkedListTabulatedFunction(double leftX, double rightX, double values[]) {
        if (leftX >= rightX) {
            throw new IllegalArgumentException("Left border is " + leftX + ", bigger than right " + rightX);
        }
        if (values.length < 2) {
            throw new IllegalArgumentException(values.length + " points given, 2 required");
        }
        head = new FunctionNode();
        head.next = head;
        head.prev = head;
        double step = (rightX - leftX) / (values.length - 1);
        resetCache();
        for (int i = 0; i < values.length; i++) {
            addNodeToTail().val = new FunctionPoint(leftX + step * i, values[i]);
        }
    }

    public LinkedListTabulatedFunction(FunctionPoint points[]) {
        if (points.length < 2) {
            throw new IllegalArgumentException("Not enough points given");
        }
        head = new FunctionNode();
        head.next = head;
        head.prev = head;
        FunctionPoint prev = null;
        for (int i = 0; i < points.length; i++) {
            FunctionPoint point = points[i];
            if (prev != null && point.getX() <= prev.getX()) {
                throw new IllegalArgumentException("Points array is not ordered");
            }
            addNodeToTail().val = new FunctionPoint(point);
            prev = point;
        }
    }

    public double getLeftDomainBorder() {
        return getPointX(0);
    }

    public double getRightDomainBorder() {
        return getPointX(pointsCount - 1);
    }

    public double getFunctionValue(double x) {
        double leftX = getLeftDomainBorder();
        double rightX = getRightDomainBorder();
        if (x < leftX || x > rightX) {
            return Double.NaN;
        }
        // binary search
        int left = 0;
        int right = getPointsCount() - 1;
        while (right - left > 1) {
            int mid = (left + right) / 2;
            if (getPointX(mid) <= x) {
                left = mid;
            } else {
                right = mid;
            }
        }

        // linear equation
        double x1 = getPointX(left);
        double x2 = getPointX(right);
        double y1 = getPointY(left);
        double y2 = getPointY(right);
        double k = (y2 - y1) / (x2 - x1);
        double b = y1 - k * x1;
        return k * x + b;
    }

    public int getPointsCount() {
        return pointsCount;
    }

    public FunctionPoint getPoint(int index) {
        if (index >= 0 && index < getPointsCount()) {
            return new FunctionPoint(getNodeByIndex(index).val);
        } else {
            throw new FunctionPointIndexOutOfBoundsException("incorrect index " + index);
        }
    }

    public void setPoint(int index, FunctionPoint point) throws InappropriateFunctionPointException {
        if (index < 0 || index >= getPointsCount()) {
            throw new FunctionPointIndexOutOfBoundsException("incorrect index " + index);
        }
        boolean valid = false;
        if (getPointsCount() == 1 && index == 0) {
            valid = true;
        } else if (index == 0) {
            valid = getPointX(index + 1) > point.getX();
        } else if (index == getPointsCount() - 1) {
            valid = getPointX(index - 1) < point.getX();
        } else {
            valid = getPointX(index - 1) < point.getX() && getPointX(index + 1) > point.getX();
        }
        if (valid) {
            getNodeByIndex(index).val = new FunctionPoint(point);
        } else {
            throw new InappropriateFunctionPointException("Failed to set point");
        }
    }

    public double getPointX(int index) {
        return getPoint(index).getX();
    }

    public void setPointX(int index, double x) throws InappropriateFunctionPointException {
        setPoint(index, new FunctionPoint(x, getPointY(index)));
    }

    public double getPointY(int index) {
        return getPoint(index).getY();
    }

    public void setPointY(int index, double y) throws InappropriateFunctionPointException {
        setPoint(index, new FunctionPoint(getPointX(index), y));
    }

    public void deletePoint(int index) {
        if (index < 0 || index >= getPointsCount()) {
            throw new FunctionPointIndexOutOfBoundsException("incorrect index " + index);
        }
        if (getPointsCount() < 3) {
            throw new IllegalStateException("trying to delete point when there are less than 3");
        }
        deleteNodeByIndex(index);
    }

    public void addPoint(FunctionPoint point) throws InappropriateFunctionPointException {
        int index;
        if (point.getX() < getLeftDomainBorder()) {
            index = 0;
        } else if (point.getX() > getRightDomainBorder()) {
            index = getPointsCount();
        } else {
            // binary search
            int left = 0;
            int right = getPointsCount() - 1;
            while (right - left > 1) {
                int mid = (left + right) / 2;
                if (getPointX(mid) <= point.getX()) {
                    left = mid;
                } else {
                    right = mid;
                }
            }
            if (Math.abs(getPointX(right) - point.getX()) < 1e-9 || Math.abs(getPointX(left) - point.getX()) < 1e-9) {
                throw new InappropriateFunctionPointException("point X matches existing");
            }
            index = right;
        }
        addNodeByIndex(index);
        setPoint(index, point);
    }

    public LinkedListTabulatedFunction() { // нужен для сериализации и клонирования
        head = new FunctionNode();
        pointsCount = 0;
        head.next = head;
        head.prev = head;
        resetCache();
    }

    private final void resetCache() {
        currentNode = head;
        currentIndex = -1;
    }

    private FunctionNode getNodeByIndex(int index) {
        if (index < 0 || index >= pointsCount) {
            throw new IndexOutOfBoundsException();
        }
        FunctionNode node;
        int nodeIndex;
        int headDistance = index + 1;
        int tailDistance = getPointsCount() - 1 - index;
        int currentDistance = currentIndex >= 0 ? Math.abs(index - currentIndex) : Integer.MAX_VALUE;
        if (currentDistance <= headDistance && currentDistance <= tailDistance) {
            node = currentNode;
            nodeIndex = currentIndex;
        } else if (headDistance <= tailDistance) {
            node = head.next;
            nodeIndex = 0;
        } else {
            node = head.prev;
            nodeIndex = pointsCount - 1;
        }

        while (nodeIndex < index) {
            node = node.next;
            nodeIndex++;
        }

        while (nodeIndex > index) {
            node = node.prev;
            nodeIndex--;
        }
        currentNode = node;
        currentIndex = index;
        return node;
    }

    private FunctionNode addNodeToTail() {
        return addNodeByIndex(pointsCount);
    }

    private final FunctionNode addNodeByIndex(int index) {
        if (index < 0 || index > pointsCount) {
            throw new IndexOutOfBoundsException();
        }
        FunctionNode node;
        if (index == 0) {
            node = head;
        } else {
            node = getNodeByIndex(index - 1);
        }
        node.next.prev = new FunctionNode(); // prev of orig next is new
        node.next.prev.next = node.next; // new list next is next of orig
        node.next = node.next.prev; // next of orig is new
        node.next.prev = node; // next of new is orig
        pointsCount++;
        resetCache();
        return node.next;
    }

    private FunctionNode deleteNodeByIndex(int index) {
        if (index < 0 || index >= pointsCount) {
            throw new IndexOutOfBoundsException();
        }
        FunctionNode node = head;
        for (int i = 0; i <= index; i++) {
            node = node.next;
        }
        node.next.prev = node.prev;
        node.prev.next = node.next;
        pointsCount--;
        resetCache();
        return node; // maybe clear node.next and node.prev = null
    }

    @Override
    public Iterator<FunctionPoint> iterator() {
        return new Iterator<FunctionPoint>() {
            int count = 0;
            FunctionNode el = head;

            @Override
            public boolean hasNext() {
                return count < pointsCount;
            }

            @Override
            public FunctionPoint next() {
                if (!hasNext()) {
                    throw new NoSuchElementException();
                }
                el = el.next;
                count++;
                return new FunctionPoint(el.val);
            }
        };
    }

    @Override
    public void readExternal(ObjectInput in) throws IOException, ClassNotFoundException {
        int count = in.readInt();
        for (int i = 0; i < count; i++) {
            double x = in.readDouble();
            double y = in.readDouble();
            addNodeToTail().val = new FunctionPoint(x, y);
        }
    }

    @Override
    public void writeExternal(ObjectOutput out) throws IOException {
        out.writeInt(pointsCount);
        for (FunctionPoint point : this) {
            out.writeDouble(point.getX());
            out.writeDouble(point.getY());
        }
    }

    @Override
    public String toString() {
        StringBuffer buf = new StringBuffer();
        for (FunctionPoint point : this) {
            buf.append(point.toString()).append(", ");
        }
        return buf.toString();
    }

    @Override
    public boolean equals(Object obj) {
        if (obj == this) {
            return true;
        }
        if (!(obj instanceof TabulatedFunction)) {
            return false;
        }
        TabulatedFunction other = (TabulatedFunction) obj;
        if (getPointsCount() != other.getPointsCount()) {
            return false;
        }
        if (other instanceof LinkedListTabulatedFunction) {
            LinkedListTabulatedFunction otherList = (LinkedListTabulatedFunction) other;
            FunctionNode node1 = head.next;
            FunctionNode node2 = otherList.head.next;
            for (int i = 0; i < pointsCount; i++) {
                if (!node1.val.equals(node2.val)) {
                    return false;
                }
                node1 = node1.next;
                node2 = node2.next;
            }
        } else {
            FunctionNode node1 = head.next;
            for (int i = 0; i < getPointsCount(); i++) {
                if (!node1.val.equals(other.getPoint(i))) {
                    return false;
                }
                node1 = node1.next;
            }
        }
        return true;
    }

    @Override
    public int hashCode() {
        int hash = pointsCount;
        for (FunctionPoint point : this) {
            hash = hash ^ point.hashCode();
        }
        return hash;
    }

    @Override
    public Object clone() {
        try {
            LinkedListTabulatedFunction copy = (LinkedListTabulatedFunction) super.clone();
            copy.head = new FunctionNode();
            copy.head.next = copy.head;
            copy.head.prev = copy.head;
            copy.pointsCount = 0;

            FunctionNode sourceNode = head.next;
            FunctionNode previousCopyNode = copy.head;
            while (sourceNode != head) {
                FunctionNode copyNode = new FunctionNode((FunctionPoint) sourceNode.val.clone());
                previousCopyNode.next = copyNode;
                copyNode.prev = previousCopyNode;
                previousCopyNode = copyNode;
                sourceNode = sourceNode.next;
                copy.pointsCount++;
            }
            previousCopyNode.next = copy.head;
            copy.head.prev = previousCopyNode;
            copy.resetCache();
            return copy;
        } catch (CloneNotSupportedException e) {
            throw new AssertionError(e);
        }
    }

    public static class LinkedListTabulatedFunctionFactory implements TabulatedFunctionFactory{

        @Override
        public TabulatedFunction createTabulatedFunction(double leftX, double rightX, int pointsCount) {
            return new LinkedListTabulatedFunction(leftX, rightX, pointsCount);
        }

        @Override
        public TabulatedFunction createTabulatedFunction(double leftX, double rightX, double[] values) {
            return new LinkedListTabulatedFunction(leftX, rightX, values);
        }

        @Override
        public TabulatedFunction createTabulatedFunction(FunctionPoint[] points) {
            return new LinkedListTabulatedFunction(points);
        }
    }
}
