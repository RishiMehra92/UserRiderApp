package com.inride.client.core.common

import android.content.Context
import android.content.res.TypedArray
import android.os.Parcel
import android.os.Parcelable
import android.util.AttributeSet
import com.inride.client.core.util.AppLogger
import android.view.MotionEvent
import android.view.VelocityTracker
import android.view.View
import android.view.ViewConfiguration
import android.view.ViewGroup
import androidx.annotation.IntDef
import androidx.annotation.NonNull
import androidx.coordinatorlayout.widget.CoordinatorLayout
import androidx.core.view.NestedScrollingChild
import androidx.core.view.ViewCompat
import androidx.customview.view.AbsSavedState
import androidx.customview.widget.ViewDragHelper
import java.lang.annotation.Retention
import java.lang.annotation.RetentionPolicy
import java.lang.ref.WeakReference

/**
 * An interaction behavior plugin for a child view of [CoordinatorLayout] to make it work as
 * a bottom sheet.
 */
class TopSheetBehavior<V : View> : CoordinatorLayout.Behavior<V> {
    private val logger = AppLogger.create<TopSheetBehavior<*>>()

    /**
     * Callback for monitoring events about bottom sheets.
     */
    abstract class TopSheetCallback {

        /**
         * Called when the bottom sheet changes its state.
         *
         * @param bottomSheet The bottom sheet view.
         * @param newState    The new state. This will be one of [STATE_DRAGGING],
         *                    [STATE_SETTLING], [STATE_EXPANDED],
         *                    [STATE_COLLAPSED], or [STATE_HIDDEN].
         */
        abstract fun onStateChanged(bottomSheet: View, @State newState: Int)

        /**
         * Called when the bottom sheet is being dragged.
         *
         * @param bottomSheet The bottom sheet view.
         * @param slideOffset The new offset of this bottom sheet within its range, from 0 to 1
         *                    when it is moving upward, and from 0 to -1 when it moving downward.
         */
        abstract fun onSlide(bottomSheet: View, slideOffset: Float)
    }

    companion object {
        const val STATE_DRAGGING = 1
        const val STATE_SETTLING = 2
        const val STATE_EXPANDED = 3
        const val STATE_COLLAPSED = 4
        const val STATE_HIDDEN = 5

        private const val HIDE_THRESHOLD = 0.5f
        private const val HIDE_FRICTION = 0.1f

        /**
         * A utility function to get the [TopSheetBehavior] associated with the view.
         *
         * @param view The [View] with [TopSheetBehavior].
         * @return The [TopSheetBehavior] associated with the view.
         */
        @NonNull
        @Suppress("UNCHECKED_CAST")
        fun <V : View> from(view: V): TopSheetBehavior<V> {
            val params = view.layoutParams
            if (params !is CoordinatorLayout.LayoutParams) {
                throw IllegalArgumentException("The view is not a child of CoordinatorLayout")
            }
            val behavior = params.behavior
            if (behavior !is TopSheetBehavior<*>) {
                throw IllegalArgumentException("The view is not associated with TopSheetBehavior")
            }
            return behavior as TopSheetBehavior<V>
        }

        internal fun constrain(amount: Int, low: Int, high: Int): Int {
            return if (amount < low) low else Math.min(amount, high)
        }
    }

    @IntDef(STATE_EXPANDED, STATE_COLLAPSED, STATE_DRAGGING, STATE_SETTLING, STATE_HIDDEN)
    @Retention(RetentionPolicy.SOURCE)
    annotation class State

    private val mMaximumVelocity: Float

    private var mPeekHeight: Int = 0

    private var mMinOffset: Int = 0

    private var mMaxOffset: Int = 0

    private var mHideable: Boolean = false

    private var mSkipCollapsed: Boolean = false

    @State
    private var mState: Int = STATE_COLLAPSED

    private var mViewDragHelper: ViewDragHelper? = null

    private var mIgnoreEvents: Boolean = false

    private var mLastNestedScrollDy: Int = 0

    private var mNestedScrolled: Boolean = false

    private var mViewRef: WeakReference<V>? = null

    private var mNestedScrollingChildRef: WeakReference<View>? = null

    private var mCallback: TopSheetCallback? = null

    private var mVelocityTracker: VelocityTracker? = null

    private var mActivePointerId: Int = 0

    private var mInitialY: Int = 0

    private var mLocked: Boolean = false

    private var mTouchingScrollingChild: Boolean = false

    constructor(context: Context, attrs: AttributeSet) : super(context, attrs) {
        val a = context.obtainStyledAttributes(
            attrs,
            com.google.android.material.R.styleable.BottomSheetBehavior_Layout
        )
        setPeekHeight(
            a.getDimensionPixelSize(
                com.google.android.material.R.styleable.BottomSheetBehavior_Layout_behavior_peekHeight,
                0
            )
        )
        setHideable(
            a.getBoolean(
                com.google.android.material.R.styleable.BottomSheetBehavior_Layout_behavior_hideable,
                false
            )
        )
        setSkipCollapsed(
            a.getBoolean(
                com.google.android.material.R.styleable.BottomSheetBehavior_Layout_behavior_skipCollapsed,
                false
            )
        )
        a.recycle()
        val configuration = ViewConfiguration.get(context)
        mMaximumVelocity = configuration.scaledMaximumFlingVelocity.toFloat()
    }

    fun setLocked(locked: Boolean) {
        mLocked = locked
    }

    override fun onSaveInstanceState(
        parent: CoordinatorLayout,
        child: V
    ): Parcelable {
        return SavedState(super.onSaveInstanceState(parent, child)!!, mState)
    }

    override fun onRestoreInstanceState(
        parent: CoordinatorLayout,
        child: V,
        state: Parcelable
    ) {
        val ss = state as SavedState
        val superState = ss.superState!!
        super.onRestoreInstanceState(parent, child, superState)
        // Intermediate states are restored as collapsed state
        mState = when {
            ss.state == STATE_DRAGGING || ss.state == STATE_SETTLING -> STATE_COLLAPSED
            else -> ss.state
        }
    }

    override fun onLayoutChild(
        parent: CoordinatorLayout,
        child: V,
        layoutDirection: Int
    ): Boolean {
        if (ViewCompat.getFitsSystemWindows(parent) && !ViewCompat.getFitsSystemWindows(child)) {
            child.fitsSystemWindows = true
        }
        val savedTop = child.top
        // First let the parent lay it out
        parent.onLayoutChild(child, layoutDirection)
        // Offset the bottom sheet
        mMinOffset = Math.max(-child.height, -(child.height - mPeekHeight))
        mMaxOffset = 0
        when (mState) {
            STATE_EXPANDED -> ViewCompat.offsetTopAndBottom(child, mMaxOffset)
            STATE_HIDDEN -> if (mHideable) ViewCompat.offsetTopAndBottom(child, -child.height)
            STATE_COLLAPSED -> ViewCompat.offsetTopAndBottom(child, mMinOffset)
            STATE_DRAGGING, STATE_SETTLING -> ViewCompat.offsetTopAndBottom(child, savedTop - child.top)
        }
        if (mViewDragHelper == null) {
            mViewDragHelper = ViewDragHelper.create(parent, mDragCallback)
        }
        mViewRef = WeakReference(child)
        mNestedScrollingChildRef = WeakReference(findScrollingChild(child))
        return true
    }

    override fun onInterceptTouchEvent(
        parent: CoordinatorLayout,
        child: V,
        event: MotionEvent
    ): Boolean {
        if (getState() == STATE_DRAGGING) {
            return false
        }
        if (!child.isShown) {
            return false
        }
        val action = event.actionMasked
        // Record the velocity
        if (action == MotionEvent.ACTION_DOWN) {
            reset()
        }
        if (mVelocityTracker == null) {
            mVelocityTracker = VelocityTracker.obtain()
        }
        mVelocityTracker?.addMovement(event)
        when (action) {
            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                mTouchingScrollingChild = false
                mActivePointerId = MotionEvent.INVALID_POINTER_ID
                // Reset the ignore flag
                if (mIgnoreEvents) {
                    mIgnoreEvents = false
                    return false
                }
            }
            MotionEvent.ACTION_DOWN -> {
                val initialX = event.x.toInt()
                mInitialY = event.y.toInt()
                val scroll = mNestedScrollingChildRef?.get()
                if (scroll != null && parent.isPointInChildBounds(scroll, initialX, mInitialY)) {
                    mActivePointerId = event.getPointerId(event.actionIndex)
                    mTouchingScrollingChild = true
                }
                mIgnoreEvents = mActivePointerId == MotionEvent.INVALID_POINTER_ID &&
                        !parent.isPointInChildBounds(child, initialX, mInitialY)
            }
        }
        if (!mIgnoreEvents && mViewDragHelper?.shouldInterceptTouchEvent(event) == true) {
            return true
        }
        // We have to handle cases that the ViewDragHelper does not capture the bottom sheet because
        // it is not the top most view of its parent. This is not necessary when the touch event is
        // happening over the scrolling content as nested scrolling logic handles that case.
        val scroll = mNestedScrollingChildRef?.get()
        return action == MotionEvent.ACTION_MOVE && scroll != null &&
                !mIgnoreEvents && mState != STATE_DRAGGING &&
                !parent.isPointInChildBounds(scroll, event.x.toInt(), event.y.toInt()) &&
                Math.abs(mInitialY - event.y) > (mViewDragHelper?.touchSlop ?: 0)
    }

    override fun onTouchEvent(
        parent: CoordinatorLayout,
        child: V,
        event: MotionEvent
    ): Boolean {
        if (getState() == STATE_DRAGGING) {
            return false
        }
        if (!child.isShown) {
            return false
        }
        val action = event.actionMasked
        if (mState == STATE_DRAGGING && action == MotionEvent.ACTION_DOWN) {
            return true
        }
        if (mViewDragHelper != null) {
            // no crash
            mViewDragHelper?.processTouchEvent(event)
            // Record the velocity
            if (action == MotionEvent.ACTION_DOWN) {
                reset()
            }
            if (mVelocityTracker == null) {
                mVelocityTracker = VelocityTracker.obtain()
            }
            mVelocityTracker?.addMovement(event)
            // The ViewDragHelper tries to capture only the top-most View. We have to explicitly tell it
            // to capture the bottom sheet in case it is not captured and the touch slop is passed.
            if (action == MotionEvent.ACTION_MOVE && !mIgnoreEvents) {
                if (Math.abs(mInitialY - event.y) > (mViewDragHelper?.touchSlop ?: 0)) {
                    mViewDragHelper?.captureChildView(child, event.getPointerId(event.actionIndex))
                }
            }
        }
        return !mIgnoreEvents
    }

    override fun onStartNestedScroll(
        coordinatorLayout: CoordinatorLayout,
        child: V,
        directTargetChild: View,
        target: View,
        nestedScrollAxes: Int,
        @ViewCompat.NestedScrollType type: Int
    ): Boolean {
        if (getState() == STATE_DRAGGING) {
            return false
        }
        mLastNestedScrollDy = 0
        mNestedScrolled = false
        return (nestedScrollAxes and ViewCompat.SCROLL_AXIS_VERTICAL) != 0
    }

    override fun onNestedPreScroll(
        coordinatorLayout: CoordinatorLayout,
        child: V,
        target: View,
        dx: Int,
        dy: Int,
        consumed: IntArray,
        @ViewCompat.NestedScrollType type: Int
    ) {
        val scrollingChild = mNestedScrollingChildRef?.get()
        if (target != scrollingChild) {
            return
        }
        val currentTop = child.top
        val newTop = currentTop - dy
        if (dy > 0) { // Upward
            if (!target.canScrollVertically(1)) {
                if (newTop >= mMinOffset || mHideable) {
                    consumed[1] = dy
                    ViewCompat.offsetTopAndBottom(child, -dy)
                    setStateInternal(STATE_DRAGGING)
                } else {
                    consumed[1] = currentTop - mMinOffset
                    ViewCompat.offsetTopAndBottom(child, -consumed[1])
                    setStateInternal(STATE_COLLAPSED)
                }
            }
        } else if (dy < 0) { // Downward
            // Negative to check scrolling up, positive to check scrolling down
            if (newTop < mMaxOffset) {
                consumed[1] = dy
                ViewCompat.offsetTopAndBottom(child, -dy)
                setStateInternal(STATE_DRAGGING)
            } else {
                consumed[1] = currentTop - mMaxOffset
                ViewCompat.offsetTopAndBottom(child, -consumed[1])
                setStateInternal(STATE_EXPANDED)
            }
        }
        dispatchOnSlide(child.top)
        mLastNestedScrollDy = dy
        mNestedScrolled = true
    }

    override fun onStopNestedScroll(
        coordinatorLayout: CoordinatorLayout,
        child: V,
        target: View,
        @ViewCompat.NestedScrollType type: Int
    ) {
        if (child.top == mMaxOffset) {
            setStateInternal(STATE_EXPANDED)
            return
        }
        if (target != mNestedScrollingChildRef?.get() || !mNestedScrolled) {
            return
        }
        val top: Int
        val targetState: Int
        when {
            mLastNestedScrollDy < 0 -> {
                top = mMaxOffset
                targetState = STATE_EXPANDED
            }
            mHideable && shouldHide(child, getYVelocity()) -> {
                top = -child.height
                targetState = STATE_HIDDEN
            }
            mLastNestedScrollDy == 0 -> {
                val currentTop = child.top
                if (Math.abs(currentTop - mMinOffset) > Math.abs(currentTop - mMaxOffset)) {
                    top = mMaxOffset
                    targetState = STATE_EXPANDED
                } else {
                    top = mMinOffset
                    targetState = STATE_COLLAPSED
                }
            }
            else -> {
                top = mMinOffset
                targetState = STATE_COLLAPSED
            }
        }
        if (mViewDragHelper?.smoothSlideViewTo(child, child.left, top) == true) {
            setStateInternal(STATE_SETTLING)
            ViewCompat.postOnAnimation(child, SettleRunnable(child, targetState))
        } else {
            setStateInternal(targetState)
        }
        mNestedScrolled = false
    }

    override fun onNestedPreFling(
        coordinatorLayout: CoordinatorLayout,
        child: V,
        target: View,
        velocityX: Float,
        velocityY: Float
    ): Boolean {
        return target == mNestedScrollingChildRef?.get() &&
                (mState != STATE_EXPANDED ||
                        super.onNestedPreFling(coordinatorLayout, child, target, velocityX, velocityY))
    }

    /**
     * Sets the height of the bottom sheet when it is collapsed.
     *
     * @param peekHeight The height of the collapsed bottom sheet in pixels.
     */
    fun setPeekHeight(peekHeight: Int) {
        mPeekHeight = Math.max(0, peekHeight)
        val child = mViewRef?.get()
        if (child != null) {
            mMinOffset = Math.max(-child.height, -(child.height - mPeekHeight))
        }
    }

    fun getPeekHeight(): Int {
        return mPeekHeight
    }

    fun setHideable(hideable: Boolean) {
        mHideable = hideable
    }

    fun setSkipCollapsed(skipCollapsed: Boolean) {
        mSkipCollapsed = skipCollapsed
    }

    fun getSkipCollapsed(): Boolean {
        return mSkipCollapsed
    }

    /**
     * Sets a callback to be notified of bottom sheet events.
     *
     * @param callback The callback to notify when bottom sheet events occur.
     */
    fun setTopSheetCallback(callback: TopSheetCallback) {
        mCallback = callback
    }

    /**
     * Sets the state of the bottom sheet. The bottom sheet will transition to that state with
     * animation.
     *
     * @param state One of [STATE_COLLAPSED], [STATE_EXPANDED], or
     *              [STATE_HIDDEN].
     */
    fun setState(@State state: Int) {
        if (state == mState) {
            return
        }
        if (mViewRef == null) {
            // The view is not laid out yet; modify mState and let onLayoutChild handle it later
            if (state == STATE_COLLAPSED || state == STATE_EXPANDED ||
                (mHideable && state == STATE_HIDDEN)
            ) {
                mState = state
            }
            return
        }
        val child = mViewRef?.get() ?: return
        val top: Int = when (state) {
            STATE_COLLAPSED -> mMinOffset
            STATE_EXPANDED -> mMaxOffset
            STATE_HIDDEN -> if (mHideable) -child.height else throw IllegalArgumentException("Illegal state argument: $state")
            else -> throw IllegalArgumentException("Illegal state argument: $state")
        }
        setStateInternal(STATE_SETTLING)
        if (mViewDragHelper?.smoothSlideViewTo(child, child.left, top) == true) {
            ViewCompat.postOnAnimation(child, SettleRunnable(child, state))
        }
    }

    /**
     * Gets the current state of the bottom sheet.
     *
     * @return One of [STATE_EXPANDED], [STATE_COLLAPSED], [STATE_DRAGGING],
     * and [STATE_SETTLING].
     */
    @State
    fun getState(): Int {
        return mState
    }

    private fun setStateInternal(@State state: Int) {
        if (mState == state) {
            return
        }
        mState = state
        logger.i("State changed to: $state")
        val bottomSheet = mViewRef?.get()
        if (bottomSheet != null && mCallback != null) {
            mCallback?.onStateChanged(bottomSheet, state)
        }
    }

    private fun reset() {
        mActivePointerId = ViewDragHelper.INVALID_POINTER
        if (mVelocityTracker != null) {
            mVelocityTracker?.recycle()
            mVelocityTracker = null
        }
    }

    private fun shouldHide(child: View, yvel: Float): Boolean {
        if (child.top > mMinOffset) {
            // It should not hide, but collapse.
            return false
        }
        val newTop = child.top + yvel * HIDE_FRICTION
        return Math.abs(newTop - mMinOffset) / mPeekHeight.toFloat() > HIDE_THRESHOLD
    }

    private fun findScrollingChild(view: View): View? {
        if (view is NestedScrollingChild) {
            return view
        }
        if (view is ViewGroup) {
            for (i in 0 until view.childCount) {
                val scrollingChild = findScrollingChild(view.getChildAt(i))
                if (scrollingChild != null) {
                    return scrollingChild
                }
            }
        }
        return null
    }

    private fun getYVelocity(): Float {
        mVelocityTracker?.computeCurrentVelocity(1000, mMaximumVelocity)
        return mVelocityTracker?.getYVelocity(mActivePointerId) ?: 0f
    }

    private val mDragCallback = object : ViewDragHelper.Callback() {

        override fun tryCaptureView(child: View, pointerId: Int): Boolean {
            if (mState == STATE_DRAGGING) {
                return false
            }
            if (mTouchingScrollingChild) {
                return false
            }
            if (mState == STATE_EXPANDED && mActivePointerId == pointerId) {
                val scroll = mNestedScrollingChildRef?.get()
                if (scroll != null && scroll.canScrollVertically(-1)) {
                    // Let the content scroll up
                    return false
                }
            }
            return mViewRef?.get() == child
        }

        override fun onViewPositionChanged(changedView: View, left: Int, top: Int, dx: Int, dy: Int) {
            dispatchOnSlide(top)
        }

        override fun onViewDragStateChanged(state: Int) {
            if (state == ViewDragHelper.STATE_DRAGGING) {
                setStateInternal(STATE_DRAGGING)
            }
        }

        override fun onViewReleased(releasedChild: View, xvel: Float, yvel: Float) {
            val top: Int
            val targetState: Int
            when {
                yvel > 0 -> { // Moving up
                    top = mMaxOffset
                    targetState = STATE_EXPANDED
                }
                mHideable && shouldHide(releasedChild, yvel) -> {
                    top = -(mViewRef?.get()?.height ?: 0)
                    targetState = STATE_HIDDEN
                }
                yvel == 0f -> {
                    val currentTop = releasedChild.top
                    if (Math.abs(currentTop - mMinOffset) > Math.abs(currentTop - mMaxOffset)) {
                        top = mMaxOffset
                        targetState = STATE_EXPANDED
                    } else {
                        top = mMinOffset
                        targetState = STATE_COLLAPSED
                    }
                }
                else -> {
                    top = mMinOffset
                    targetState = STATE_COLLAPSED
                }
            }
            if (mViewDragHelper?.settleCapturedViewAt(releasedChild.left, top) == true) {
                setStateInternal(STATE_SETTLING)
                ViewCompat.postOnAnimation(releasedChild, SettleRunnable(releasedChild, targetState))
            } else {
                setStateInternal(targetState)
            }
        }

        override fun clampViewPositionVertical(child: View, top: Int, dy: Int): Int {
            return constrain(top, if (mHideable) -child.height else mMinOffset, mMaxOffset)
        }

        override fun clampViewPositionHorizontal(child: View, left: Int, dx: Int): Int {
            return child.left
        }

        override fun getViewVerticalDragRange(child: View): Int {
            return if (mHideable) {
                child.height
            } else {
                mMaxOffset - mMinOffset
            }
        }
    }

    private fun dispatchOnSlide(top: Int) {
        val bottomSheet = mViewRef?.get()
        if (bottomSheet != null && mCallback != null) {
            if (top < mMinOffset) {
                mCallback?.onSlide(bottomSheet, (top - mMinOffset).toFloat() / mPeekHeight)
            } else {
                mCallback?.onSlide(
                    bottomSheet,
                    (top - mMinOffset).toFloat() / (mMaxOffset - mMinOffset)
                )
            }
        }
    }

    private inner class SettleRunnable(
        private val mView: View,
        @State private val mTargetState: Int
    ) : Runnable {

        override fun run() {
            if (mViewDragHelper != null && mViewDragHelper?.continueSettling(true) == true) {
                ViewCompat.postOnAnimation(mView, this)
            } else {
                setStateInternal(mTargetState)
            }
        }
    }

    protected class SavedState : AbsSavedState {
        @State
        val state: Int

        constructor(source: Parcel, loader: ClassLoader?) : super(source, loader) {
            state = source.readInt()
        }

        constructor(superState: Parcelable, @State state: Int) : super(superState) {
            this.state = state
        }

        override fun writeToParcel(out: Parcel, flags: Int) {
            super.writeToParcel(out, flags)
            out.writeInt(state)
        }

        companion object {
            @JvmField
            val CREATOR: Parcelable.ClassLoaderCreator<SavedState> =
                object : Parcelable.ClassLoaderCreator<SavedState> {
                    override fun createFromParcel(p: Parcel, loader: ClassLoader?): SavedState {
                        return SavedState(p, loader)
                    }

                    override fun createFromParcel(p: Parcel): SavedState {
                        return SavedState(p, null)
                    }

                    override fun newArray(size: Int): Array<SavedState?> {
                        return arrayOfNulls(size)
                    }
                }
        }
    }
}
