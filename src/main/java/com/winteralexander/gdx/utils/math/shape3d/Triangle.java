package com.winteralexander.gdx.utils.math.shape3d;

import com.badlogic.gdx.math.Intersector;
import com.badlogic.gdx.math.Plane;
import com.badlogic.gdx.math.Polygon;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.math.collision.Ray;

import static com.winteralexander.gdx.utils.Validation.ensureNotNull;

/**
 * A triangle in 3D space
 * <p>
 * Created on 2024-08-07.
 *
 * @author Alexander Winter
 */
public class Triangle {
	public final Vector3 p1 = new Vector3();
	public final Vector3 p2 = new Vector3();
	public final Vector3 p3 = new Vector3();

	private final Vector3 normal = new Vector3();

	private final Vector3 tmpBarycentric = new Vector3();

	private final Vector3 tmpDir1 = new Vector3(), tmpDir2 = new Vector3();
	private final Ray tmpRay1 = new Ray(), tmpRay2 = new Ray(), tmpRay3 = new Ray();

	public Triangle() {}

	public Triangle(float[] array) {
		set(array);
	}

	public Triangle(float[] array, int offset) {
		set(array, offset);
	}

	// clang-format off
	public Triangle(float x1, float y1, float z1,
			float x2, float y2, float z2,
			float x3, float y3, float z3) {
		// clang-format on
		set(x1, y1, z1, x2, y2, z2, x3, y3, z3);
	}

	public Triangle(Vector3 p1, Vector3 p2, Vector3 p3) {
		set(p1, p2, p3);
	}

	public Triangle(Triangle other) {
		this(other.p1, other.p2, other.p3);
	}

	public Vector3 getNormal() {
		normal.set(p3.x - p1.x, p3.y - p1.y, p3.z - p1.z);
		normal.crs(p2.x - p1.x, p2.y - p1.y, p2.z - p1.z);
		normal.scl(-1f).nor();

		return normal;
	}

	// clang-format off
	public Triangle set(float x1, float y1, float z1,
			float x2, float y2, float z2,
			float x3, float y3, float z3) {
		// clang-format on
		p1.set(x1, y1, z1);
		p2.set(x2, y2, z2);
		p3.set(x3, y3, z3);
		return this;
	}

	public Triangle set(float[] array) {
		return set(array, 0);
	}

	public Triangle set(float[] array, int offset) {
		return set(array[offset],
				array[offset + 1],
				array[offset + 2],
				array[offset + 3],
				array[offset + 4],
				array[offset + 5],
				array[offset + 6],
				array[offset + 7],
				array[offset + 8]);
	}

	public Triangle set(Vector3 p1, Vector3 p2, Vector3 p3) {
		this.p1.set(p1);
		this.p2.set(p2);
		this.p3.set(p3);
		return this;
	}

	public Triangle set(Triangle other) {
		set(other.p1, other.p2, other.p3);
		return this;
	}

	public Triangle add(float x, float y, float z) {
		p1.add(x, y, z);
		p2.add(x, y, z);
		p3.add(x, y, z);
		return this;
	}

	public Triangle add(Vector3 addend) {
		return add(addend.x, addend.y, addend.z);
	}

	public Triangle sub(float x, float y, float z) {
		p1.sub(x, y, z);
		p2.sub(x, y, z);
		p3.sub(x, y, z);
		return this;
	}

	public Triangle sub(Vector3 subtract) {
		return sub(subtract.x, subtract.y, subtract.z);
	}

	public boolean epsilonEquals(Triangle other, float epsilon) {
		return p1.epsilonEquals(other.p1, epsilon) && p2.epsilonEquals(other.p2, epsilon)
				&& p3.epsilonEquals(other.p3, epsilon);
	}

	public Vector3 getBarycentricCoordinates(Vector3 point) {
		tmpDir1.set(p2).sub(p1);
		tmpDir2.set(tmpDir1).crs(getNormal());

		float len2 = tmpDir1.len2();
		float height2 = tmpDir2.dot(p3.x - p1.x, p3.y - p1.y, p3.z - p1.z);

		float x = tmpDir1.dot(point.x - p1.x, point.y - p1.y, point.z - p1.z) / len2;
		float y = tmpDir2.dot(point.x - p1.x, point.y - p1.y, point.z - p1.z) / height2;

		float xC = tmpDir1.dot(p3.x - p1.x, p3.y - p1.y, p3.z - p1.z) / len2;

		tmpBarycentric.x = (1f - x) + y * (xC - 1f);
		tmpBarycentric.y = (x - xC) + xC * (1f - y);
		tmpBarycentric.z = 1f - tmpBarycentric.x - tmpBarycentric.y;

		return tmpBarycentric;
	}

	public float getArea() {
		tmpDir1.set(p2).sub(p1);
		tmpDir2.set(tmpDir1).crs(getNormal()).nor();

		float base = tmpDir1.len();
		float height = Math.abs(tmpDir2.dot(p3.x - p1.x, p3.y - p1.y, p3.z - p1.z));

		return base * height / 2f;
	}

	public float getArea(Plane plane) {
		tmpRay1.set(p1, plane.normal);
		tmpRay2.set(p2, plane.normal);
		tmpRay3.set(p3, plane.normal);
		if(!Intersector.intersectRayPlane(tmpRay1, plane, tmpRay1.origin)) {
			tmpRay1.direction.scl(-1f);
			Intersector.intersectRayPlane(tmpRay1, plane, tmpRay1.origin);
		}
		if(!Intersector.intersectRayPlane(tmpRay2, plane, tmpRay2.origin)) {
			tmpRay2.direction.scl(-1f);
			Intersector.intersectRayPlane(tmpRay2, plane, tmpRay2.origin);
		}
		if(!Intersector.intersectRayPlane(tmpRay3, plane, tmpRay3.origin)) {
			tmpRay3.direction.scl(-1f);
			Intersector.intersectRayPlane(tmpRay3, plane, tmpRay3.origin);
		}

		tmpDir1.set(tmpRay2.origin).sub(tmpRay1.origin);
		tmpDir2.set(tmpDir1).crs(plane.normal).nor();

		float base = tmpDir1.len();
		float height = Math.abs(
				tmpDir2.dot(tmpRay3.origin.x - tmpRay1.origin.x,
						tmpRay3.origin.y - tmpRay1.origin.y,
						tmpRay3.origin.z - tmpRay1.origin.z));

		return base * height / 2f;
	}

	public void project(Plane plane, Vector3 axisX, Polygon out) {
		Vector3 axisY = tmpDir1.set(axisX).crs(plane.normal).nor();
		if(out.getVertexCount() != 3)
			throw new IllegalArgumentException("Provided polygon must have 3 vertices");

		out.getVertices()[0] = axisX.dot(p1);
		out.getVertices()[1] = axisY.dot(p1);

		out.getVertices()[2] = axisX.dot(p2);
		out.getVertices()[3] = axisY.dot(p2);

		out.getVertices()[4] = axisX.dot(p3);
		out.getVertices()[5] = axisY.dot(p3);

		out.dirty();
	}

	public void toArray(float[] out) {
		toArray(out, 0);
	}

	public void toArray(float[] out, int offset) {
		ensureNotNull(out, "out");
		if(out.length < offset + 9)
			throw new IllegalArgumentException("Not enough space in provided array");

		out[offset] = p1.x;
		out[offset + 1] = p1.y;
		out[offset + 2] = p1.z;

		out[offset + 3] = p2.x;
		out[offset + 4] = p2.y;
		out[offset + 5] = p2.z;

		out[offset + 6] = p3.x;
		out[offset + 7] = p3.y;
		out[offset + 8] = p3.z;
	}

	public Vector3 getPoint(int number) {
		switch(number) {
			case 1:
				return p1;
			case 2:
				return p2;
			case 3:
				return p3;
			default:
				throw new IllegalArgumentException("Point number must be 1, 2 or 3");
		}
	}

	public Triangle cpy() {
		return new Triangle(this);
	}

	@Override
	public String toString() {
		return p1 + ", " + p2 + ", " + p3;
	}

	public String toJavaString() {
		StringBuilder sb = new StringBuilder("new Triangle(");

		for(int i = 1; i <= 3; i++) {
			Vector3 p = getPoint(i);
			sb.append(p.x)
					.append("f, ")
					.append(p.y)
					.append("f, ")
					.append(p.z)
					.append(i == 3 ? "f)" : "f, ");
		}

		return sb.toString();
	}
}
